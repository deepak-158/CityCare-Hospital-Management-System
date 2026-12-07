import { useCallback, useEffect, useState } from 'react';
import { api } from '../api.js';
import { Alert, Badge, Table, Tabs, bloodLabel, fmt, useAction } from '../ui.jsx';

function Overview() {
  const [s, setS] = useState(null);
  useEffect(() => { api('/admin/stats').then(setS).catch(() => {}); }, []);
  if (!s) return <p className="muted">Loading...</p>;
  const max = Math.max(1, ...s.bloodGroups.map((b) => b.count));
  return (
    <>
      <div className="stats">
        <div className="stat"><b>{s.patients}</b><span>Patients</span></div>
        <div className="stat"><b>{s.doctors}</b><span>Doctors</span></div>
        <div className="stat"><b>{s.appointments}</b><span>Appointments</span></div>
      </div>
      <div className="card">
        <h3>Patients by blood group</h3>
        {s.bloodGroups.length === 0 && <p className="muted">No data yet.</p>}
        {s.bloodGroups.map((b) => (
          <div className="bar-row" key={b.bloodGroupType ?? 'none'}>
            <span className="bar-label">{bloodLabel(b.bloodGroupType)}</span>
            <div className="bar"><div style={{ width: `${(b.count / max) * 100}%` }} /></div>
            <span>{b.count}</span>
          </div>
        ))}
      </div>
    </>
  );
}

function Doctors() {
  const [rows, setRows] = useState([]);
  const [f, setF] = useState({ name: '', email: '', password: '', specialization: '' });
  const { error, ok, busy, run } = useAction();
  const load = useCallback(() => api('/public/doctors').then(setRows).catch(() => {}), []);
  useEffect(() => { load(); }, [load]);
  const submit = (e) => {
    e.preventDefault();
    run(async () => {
      await api('/admin/doctors', { method: 'POST', body: f });
      setF({ name: '', email: '', password: '', specialization: '' });
      load();
    }, 'Doctor added');
  };
  return (
    <div className="grid2">
      <div className="card">
        <h3>Doctors</h3>
        <Table rows={rows} columns={[
          { h: 'Name', r: (d) => d.name }, { h: 'Specialization', r: (d) => d.specialization }, { h: 'Email', r: (d) => d.email },
        ]} />
      </div>
      <form className="card" onSubmit={submit}>
        <h3>Add a doctor</h3>
        <Alert>{error}</Alert><Alert kind="success">{ok}</Alert>
        <label>Name<input required value={f.name} onChange={(e) => setF({ ...f, name: e.target.value })} /></label>
        <label>Specialization<input required value={f.specialization} onChange={(e) => setF({ ...f, specialization: e.target.value })} /></label>
        <label>Login email<input type="email" required value={f.email} onChange={(e) => setF({ ...f, email: e.target.value })} /></label>
        <label>Temporary password<input type="password" required minLength={6} value={f.password} onChange={(e) => setF({ ...f, password: e.target.value })} /></label>
        <button className="btn" disabled={busy}>Create doctor</button>
      </form>
    </div>
  );
}

function Patients() {
  const SIZE = 10;
  const [page, setPage] = useState(0);
  const [rows, setRows] = useState([]);
  useEffect(() => { api(`/admin/patients?page=${page}&size=${SIZE}`).then(setRows).catch(() => {}); }, [page]);
  return (
    <div className="card">
      <h3>Patients</h3>
      <Table rows={rows} columns={[
        { h: 'Name', r: (p) => p.name }, { h: 'Email', r: (p) => p.email }, { h: 'Gender', r: (p) => p.gender || '-' },
        { h: 'Birth date', r: (p) => p.birthDate || '-' }, { h: 'Blood', r: (p) => bloodLabel(p.bloodGroup) },
        { h: 'Insurance', r: (p) => (p.insurance ? p.insurance.provider : '-') },
      ]} />
      <div className="pager">
        <button className="btn small ghost" disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
        <span className="muted">Page {page + 1}</span>
        <button className="btn small ghost" disabled={rows.length < SIZE} onClick={() => setPage(page + 1)}>Next</button>
      </div>
    </div>
  );
}

function Appointments() {
  const [rows, setRows] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const { error, ok, run } = useAction();
  const load = useCallback(() => api('/admin/appointments').then(setRows).catch(() => {}), []);
  useEffect(() => { load(); api('/public/doctors').then(setDoctors).catch(() => {}); }, [load]);
  const reassign = (a, doctorId) => {
    if (!doctorId || Number(doctorId) === a.doctor.id) return;
    if (!window.confirm('Reassign this appointment to the selected doctor?')) return;
    run(() => api(`/admin/appointments/${a.id}/reassign/${doctorId}`, { method: 'PUT' }), 'Appointment reassigned').then(load);
  };
  return (
    <div className="card">
      <h3>All appointments</h3>
      <Alert>{error}</Alert><Alert kind="success">{ok}</Alert>
      <Table rows={rows} columns={[
        { h: 'When', r: (a) => fmt(a.appointmentTime) }, { h: 'Patient', r: (a) => a.patientName },
        { h: 'Doctor', r: (a) => a.doctor.name }, { h: 'Reason', r: (a) => a.reason || '-' },
        { h: 'Status', r: (a) => <Badge status={a.status} /> },
        { h: 'Reassign', r: (a) => a.status === 'BOOKED' && (
          <select value="" onChange={(e) => reassign(a, e.target.value)}>
            <option value="">Move to...</option>
            {doctors.filter((d) => d.id !== a.doctor.id).map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
          </select>
        ) },
      ]} />
    </div>
  );
}

function Departments() {
  const [depts, setDepts] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [name, setName] = useState('');
  const [pick, setPick] = useState({}); // departmentId -> doctorId to add
  const { error, ok, busy, run } = useAction();
  const load = useCallback(() => api('/public/departments').then(setDepts).catch(() => {}), []);
  useEffect(() => { load(); api('/public/doctors').then(setDoctors).catch(() => {}); }, [load]);

  const act = (fn, msg) => run(fn, msg).then(load);
  const create = (e) => {
    e.preventDefault();
    act(async () => { await api('/admin/departments', { method: 'POST', body: { name } }); setName(''); }, 'Department created');
  };
  const addDoc = (d) => pick[d.id] && act(() => api(`/admin/departments/${d.id}/doctors/${pick[d.id]}`, { method: 'POST' }), 'Doctor added');
  const removeDoc = (d, doc) => act(() => api(`/admin/departments/${d.id}/doctors/${doc.id}`, { method: 'DELETE' }), 'Doctor removed');
  const makeHead = (d, doc) => act(() => api(`/admin/departments/${d.id}/head/${doc.id}`, { method: 'PUT' }), 'Head updated');
  const remove = (d) => {
    if (window.confirm(`Delete department "${d.name}"?`)) act(() => api(`/admin/departments/${d.id}`, { method: 'DELETE' }), 'Department deleted');
  };

  return (
    <>
      <form className="card" onSubmit={create}>
        <h3>New department</h3>
        <Alert>{error}</Alert><Alert kind="success">{ok}</Alert>
        <div className="inline">
          <input required maxLength={100} placeholder="e.g. Neurology" value={name} onChange={(e) => setName(e.target.value)} />
          <button className="btn" disabled={busy}>Create</button>
        </div>
      </form>
      {depts.length === 0 && <p className="muted">No departments yet.</p>}
      {depts.map((d) => (
        <div className="card" key={d.id}>
          <div className="row-between">
            <h3>{d.name}</h3>
            <button className="btn small danger" onClick={() => remove(d)}>Delete</button>
          </div>
          <p className="muted">Head: {d.headDoctorName || 'not set'}</p>
          {d.doctors.length === 0 && <p className="muted">No doctors assigned.</p>}
          <ul className="plain">
            {d.doctors.map((doc) => (
              <li key={doc.id} className="row-between">
                <span>{doc.name} <span className="muted">({doc.specialization})</span>{d.headDoctorId === doc.id && ' (head)'}</span>
                <span>
                  {d.headDoctorId !== doc.id && <button className="btn small ghost" onClick={() => makeHead(d, doc)}>Make head</button>}{' '}
                  <button className="btn small ghost" onClick={() => removeDoc(d, doc)}>Remove</button>
                </span>
              </li>
            ))}
          </ul>
          <div className="inline">
            <select value={pick[d.id] || ''} onChange={(e) => setPick({ ...pick, [d.id]: e.target.value })}>
              <option value="">Add a doctor...</option>
              {doctors.filter((x) => !d.doctors.some((y) => y.id === x.id)).map((x) => <option key={x.id} value={x.id}>{x.name}</option>)}
            </select>
            <button className="btn small" onClick={() => addDoc(d)}>Add</button>
          </div>
        </div>
      ))}
    </>
  );
}

export default function Admin() {
  const [tab, setTab] = useState('overview');
  return (
    <>
      <h1>Admin dashboard</h1>
      <Tabs active={tab} onChange={setTab} tabs={[['overview', 'Overview'], ['doctors', 'Doctors'], ['depts', 'Departments'], ['patients', 'Patients'], ['appts', 'Appointments']]} />
      {tab === 'overview' && <Overview />}
      {tab === 'doctors' && <Doctors />}
      {tab === 'depts' && <Departments />}
      {tab === 'patients' && <Patients />}
      {tab === 'appts' && <Appointments />}
    </>
  );
}
