import { useCallback, useEffect, useState } from 'react';
import { api } from '../api.js';
import { Alert, Badge, Table, Tabs, fmt, useAction } from '../ui.jsx';

export default function Doctor() {
  const [rows, setRows] = useState([]);
  const [filter, setFilter] = useState('BOOKED');
  const { error, run } = useAction();
  const load = useCallback(() => api('/doctors/appointments').then(setRows).catch(() => {}), []);
  useEffect(() => { load(); }, [load]);

  const complete = (id) => run(() => api(`/doctors/appointments/${id}/complete`, { method: 'PUT' })).then(load);
  const shown = rows.filter((a) => filter === 'ALL' || a.status === filter);
  const count = (s) => rows.filter((a) => a.status === s).length;

  return (
    <>
      <h1>Doctor dashboard</h1>
      <div className="stats">
        <div className="stat"><b>{count('BOOKED')}</b><span>Upcoming</span></div>
        <div className="stat"><b>{count('COMPLETED')}</b><span>Completed</span></div>
        <div className="stat"><b>{count('CANCELLED')}</b><span>Cancelled</span></div>
      </div>
      <Tabs active={filter} onChange={setFilter} tabs={[['BOOKED', 'Upcoming'], ['COMPLETED', 'Completed'], ['CANCELLED', 'Cancelled'], ['ALL', 'All']]} />
      <div className="card">
        <Alert>{error}</Alert>
        <Table rows={shown} empty="No appointments in this view." columns={[
          { h: 'When', r: (a) => fmt(a.appointmentTime) },
          { h: 'Patient', r: (a) => a.patientName },
          { h: 'Reason', r: (a) => a.reason || '-' },
          { h: 'Status', r: (a) => <Badge status={a.status} /> },
          { h: '', r: (a) => a.status === 'BOOKED' && <button className="btn small" onClick={() => complete(a.id)}>Mark completed</button> },
        ]} />
      </div>
    </>
  );
}
