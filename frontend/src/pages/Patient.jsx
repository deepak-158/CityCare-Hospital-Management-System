import { useCallback, useEffect, useState } from 'react';
import { api } from '../api.js';
import { Alert, Badge, Table, Tabs, bloodLabel, fmt, nowLocalInput, useAction } from '../ui.jsx';

const BLOOD = ['A_POSITIVE', 'A_NEGATIVE', 'B_POSITIVE', 'B_NEGATIVE', 'AB_POSITIVE', 'AB_NEGATIVE', 'O_POSITIVE', 'O_NEGATIVE'];

function Book({ onBooked }) {
  const [doctors, setDoctors] = useState([]);
  const [depts, setDepts] = useState([]);
  const [dept, setDept] = useState('');
  const [spec, setSpec] = useState('');
  const [f, setF] = useState({ doctorId: '', appointmentTime: '', reason: '' });
  const { error, busy, run } = useAction();
  useEffect(() => {
    api('/public/doctors').then(setDoctors).catch(() => {});
    api('/public/departments').then(setDepts).catch(() => {});
  }, []);
  const specs = [...new Set(doctors.map((d) => d.specialization))];
  const inDept = dept ? new Set((depts.find((x) => String(x.id) === dept)?.doctors || []).map((d) => d.id)) : null;
  const shown = doctors.filter((d) => (!spec || d.specialization === spec) && (!inDept || inDept.has(d.id)));

  const submit = (e) => {
    e.preventDefault();
    run(async () => {
      await api('/patients/appointments', { method: 'POST', body: { ...f, doctorId: Number(f.doctorId) } });
      onBooked();
    });
  };
  return (
    <form className="card" onSubmit={submit}>
      <h3>Book an appointment</h3>
      <Alert>{error}</Alert>
      <div className="grid3">
        <label>Department
          <select value={dept} onChange={(e) => { setDept(e.target.value); setF({ ...f, doctorId: '' }); }}>
            <option value="">All</option>
            {depts.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
          </select>
        </label>
        <label>Specialization
          <select value={spec} onChange={(e) => { setSpec(e.target.value); setF({ ...f, doctorId: '' }); }}>
            <option value="">All</option>
            {specs.map((s) => <option key={s}>{s}</option>)}
          </select>
        </label>
        <label>Doctor
          <select required value={f.doctorId} onChange={(e) => setF({ ...f, doctorId: e.target.value })}>
            <option value="">Select a doctor</option>
            {shown.map((d) => <option key={d.id} value={d.id}>{d.name} ({d.specialization})</option>)}
          </select>
        </label>
      </div>
      <label>Date and time
        <input type="datetime-local" required min={nowLocalInput()} value={f.appointmentTime} onChange={(e) => setF({ ...f, appointmentTime: e.target.value })} />
      </label>
      <label>Reason for visit
        <textarea rows={3} maxLength={500} value={f.reason} onChange={(e) => setF({ ...f, reason: e.target.value })} />
      </label>
      <button className="btn" disabled={busy}>{busy ? 'Booking...' : 'Book appointment'}</button>
    </form>
  );
}

function Appointments({ refreshKey }) {
  const [rows, setRows] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [edit, setEdit] = useState(null); // { id, time, doctorId }
  const { error, ok, run } = useAction();
  const load = useCallback(() => api('/patients/appointments').then(setRows).catch(() => {}), []);
  useEffect(() => { load(); }, [load, refreshKey]);
  useEffect(() => { api('/public/doctors').then(setDoctors).catch(() => {}); }, []);

  const cancel = (id) => {
    if (!window.confirm('Cancel this appointment?')) return;
    run(() => api(`/patients/appointments/${id}/cancel`, { method: 'PUT' }), 'Appointment cancelled').then(load);
  };
  const startEdit = (a) => setEdit({ id: a.id, time: a.appointmentTime.slice(0, 16), doctorId: String(a.doctor.id) });
  const saveEdit = (e) => {
    e.preventDefault();
    run(async () => {
      await api(`/patients/appointments/${edit.id}/reschedule`, {
        method: 'PUT', body: { appointmentTime: edit.time, doctorId: Number(edit.doctorId) },
      });
      setEdit(null);
      load();
    }, 'Appointment rescheduled');
  };

  return (
    <div className="card">
      <h3>My appointments</h3>
      <Alert>{error}</Alert><Alert kind="success">{ok}</Alert>
      {edit && (
        <form className="info" onSubmit={saveEdit}>
          <b>Reschedule appointment</b>
          <div className="grid2">
            <label>Doctor
              <select value={edit.doctorId} onChange={(e) => setEdit({ ...edit, doctorId: e.target.value })}>
                {doctors.map((d) => <option key={d.id} value={d.id}>{d.name} ({d.specialization})</option>)}
              </select>
            </label>
            <label>New date and time
              <input type="datetime-local" required min={nowLocalInput()} value={edit.time} onChange={(e) => setEdit({ ...edit, time: e.target.value })} />
            </label>
          </div>
          <button className="btn small">Save</button>{' '}
          <button type="button" className="btn small ghost" onClick={() => setEdit(null)}>Close</button>
        </form>
      )}
      <Table rows={rows} empty="You have no appointments yet." columns={[
        { h: 'When', r: (a) => fmt(a.appointmentTime) },
        { h: 'Doctor', r: (a) => `${a.doctor.name} (${a.doctor.specialization})` },
        { h: 'Reason', r: (a) => a.reason || '-' },
        { h: 'Status', r: (a) => <Badge status={a.status} /> },
        { h: '', r: (a) => a.status === 'BOOKED' && (
          <>
            <button className="btn small ghost" onClick={() => startEdit(a)}>Reschedule</button>{' '}
            <button className="btn small danger" onClick={() => cancel(a.id)}>Cancel</button>
          </>
        ) },
      ]} />
    </div>
  );
}

function Profile() {
  const [p, setP] = useState(null);
  const [ins, setIns] = useState({ policyNumber: '', provider: '', validUntil: '' });
  const prof = useAction();
  const insAct = useAction();
  useEffect(() => { api('/patients/profile').then(setP).catch((e) => prof.setError(e.message)); /* eslint-disable-next-line */ }, []);
  if (!p) return <div className="card"><Alert>{prof.error}</Alert><p className="muted">Loading...</p></div>;

  const saveProfile = (e) => {
    e.preventDefault();
    prof.run(async () => {
      const body = { name: p.name, birthDate: p.birthDate || null, gender: p.gender || null, bloodGroup: p.bloodGroup || null };
      setP(await api('/patients/profile', { method: 'PUT', body }));
    }, 'Profile saved');
  };
  const saveIns = (e) => {
    e.preventDefault();
    insAct.run(async () => { setP(await api('/patients/insurance', { method: 'PUT', body: ins })); }, 'Insurance saved');
  };
  const removeIns = () => insAct.run(async () => { setP(await api('/patients/insurance', { method: 'DELETE' })); }, 'Insurance removed');

  return (
    <div className="grid2">
      <form className="card" onSubmit={saveProfile}>
        <h3>My profile</h3>
        <Alert>{prof.error}</Alert><Alert kind="success">{prof.ok}</Alert>
        <label>Email<input value={p.email} disabled /></label>
        <label>Name<input required maxLength={40} value={p.name} onChange={(e) => setP({ ...p, name: e.target.value })} /></label>
        <label>Birth date<input type="date" max={nowLocalInput().slice(0, 10)} value={p.birthDate || ''} onChange={(e) => setP({ ...p, birthDate: e.target.value })} /></label>
        <label>Gender
          <select value={p.gender || ''} onChange={(e) => setP({ ...p, gender: e.target.value })}>
            <option value="">Not set</option><option>MALE</option><option>FEMALE</option><option>OTHER</option>
          </select>
        </label>
        <label>Blood group
          <select value={p.bloodGroup || ''} onChange={(e) => setP({ ...p, bloodGroup: e.target.value })}>
            <option value="">Not set</option>
            {BLOOD.map((b) => <option key={b} value={b}>{bloodLabel(b)}</option>)}
          </select>
        </label>
        <button className="btn" disabled={prof.busy}>Save profile</button>
      </form>

      <form className="card" onSubmit={saveIns}>
        <h3>Insurance</h3>
        <Alert>{insAct.error}</Alert><Alert kind="success">{insAct.ok}</Alert>
        {p.insurance && (
          <p className="info">
            <b>{p.insurance.provider}</b>, policy {p.insurance.policyNumber}, valid until {p.insurance.validUntil}{' '}
            <button type="button" className="btn small danger" onClick={removeIns}>Remove</button>
          </p>
        )}
        <label>Provider<input required value={ins.provider} onChange={(e) => setIns({ ...ins, provider: e.target.value })} /></label>
        <label>Policy number<input required value={ins.policyNumber} onChange={(e) => setIns({ ...ins, policyNumber: e.target.value })} /></label>
        <label>Valid until<input type="date" required min={nowLocalInput().slice(0, 10)} value={ins.validUntil} onChange={(e) => setIns({ ...ins, validUntil: e.target.value })} /></label>
        <button className="btn" disabled={insAct.busy}>{p.insurance ? 'Replace insurance' : 'Add insurance'}</button>
      </form>
    </div>
  );
}

export default function Patient() {
  const [tab, setTab] = useState('book');
  const [key, setKey] = useState(0);
  return (
    <>
      <h1>Patient portal</h1>
      <Tabs active={tab} onChange={setTab} tabs={[['book', 'Book appointment'], ['appts', 'My appointments'], ['profile', 'Profile and insurance']]} />
      {tab === 'book' && <Book onBooked={() => { setKey(key + 1); setTab('appts'); }} />}
      {tab === 'appts' && <Appointments refreshKey={key} />}
      {tab === 'profile' && <Profile />}
    </>
  );
}
