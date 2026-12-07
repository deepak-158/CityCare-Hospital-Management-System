import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../api.js';
import { useAuth, homeFor } from '../auth.jsx';
import { Alert, useAction } from '../ui.jsx';

function useLogin() {
  const { login } = useAuth();
  const navigate = useNavigate();
  return async (username, password) => {
    const data = await api('/auth/login', { method: 'POST', body: { username, password } });
    login(data);
    navigate(homeFor({ roles: data.roles }), { replace: true });
  };
}

export function Login() {
  const [f, setF] = useState({ username: '', password: '' });
  const { error, busy, run } = useAction();
  const doLogin = useLogin();
  return (
    <form className="card narrow" onSubmit={(e) => { e.preventDefault(); run(() => doLogin(f.username, f.password)); }}>
      <h2>Welcome back</h2>
      <Alert>{error}</Alert>
      <label>Email<input type="email" required value={f.username} onChange={(e) => setF({ ...f, username: e.target.value })} /></label>
      <label>Password<input type="password" required value={f.password} onChange={(e) => setF({ ...f, password: e.target.value })} /></label>
      <button className="btn" disabled={busy}>{busy ? 'Signing in...' : 'Log in'}</button>
      <p className="muted">New patient? <Link to="/signup">Create an account</Link></p>
    </form>
  );
}

export function Signup() {
  const [f, setF] = useState({ name: '', username: '', password: '' });
  const { error, busy, run } = useAction();
  const doLogin = useLogin();
  const submit = (e) => {
    e.preventDefault();
    run(async () => {
      await api('/auth/signup', { method: 'POST', body: f });
      await doLogin(f.username, f.password);
    });
  };
  return (
    <form className="card narrow" onSubmit={submit}>
      <h2>Create patient account</h2>
      <Alert>{error}</Alert>
      <label>Full name<input required maxLength={40} value={f.name} onChange={(e) => setF({ ...f, name: e.target.value })} /></label>
      <label>Email<input type="email" required value={f.username} onChange={(e) => setF({ ...f, username: e.target.value })} /></label>
      <label>Password (min 6 characters)<input type="password" required minLength={6} value={f.password} onChange={(e) => setF({ ...f, password: e.target.value })} /></label>
      <button className="btn" disabled={busy}>{busy ? 'Creating...' : 'Sign up'}</button>
      <p className="muted">Already registered? <Link to="/login">Log in</Link></p>
    </form>
  );
}
