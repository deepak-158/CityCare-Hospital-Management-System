import { useState } from 'react';

export const bloodLabel = (b) =>
  b ? b.replace('_POSITIVE', '+').replace('_NEGATIVE', '-') : '-';
export const fmt = (iso) => (iso ? new Date(iso).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' }) : '-');
export const nowLocalInput = () =>
  new Date(Date.now() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 16);

export function Alert({ kind = 'error', children }) {
  if (!children) return null;
  return <div className={`alert ${kind}`}>{children}</div>;
}

export function Tabs({ tabs, active, onChange }) {
  return (
    <div className="tabs">
      {tabs.map(([key, label]) => (
        <button key={key} className={key === active ? 'tab active' : 'tab'} onClick={() => onChange(key)}>
          {label}
        </button>
      ))}
    </div>
  );
}

export function Badge({ status }) {
  return <span className={`badge ${status.toLowerCase()}`}>{status}</span>;
}

export function Table({ columns, rows, empty = 'Nothing here yet.' }) {
  if (!rows || rows.length === 0) return <p className="muted">{empty}</p>;
  return (
    <div className="table-wrap">
      <table>
        <thead><tr>{columns.map((c) => <th key={c.h}>{c.h}</th>)}</tr></thead>
        <tbody>
          {rows.map((r, i) => (
            <tr key={r.id ?? i}>{columns.map((c) => <td key={c.h}>{c.r(r)}</td>)}</tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

// Runs an async action, tracking error/success messages and a busy flag.
export function useAction() {
  const [error, setError] = useState('');
  const [ok, setOk] = useState('');
  const [busy, setBusy] = useState(false);
  const run = async (fn, successMsg = '') => {
    setError(''); setOk(''); setBusy(true);
    try { const r = await fn(); setOk(successMsg); return r; }
    catch (e) { setError(e.message); }
    finally { setBusy(false); }
  };
  return { error, ok, busy, run, setError, setOk };
}
