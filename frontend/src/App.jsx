import { Navigate, Route, Routes, Link } from 'react-router-dom';
import { useAuth, homeFor } from './auth.jsx';
import { Login, Signup } from './pages/Auth.jsx';
import Patient from './pages/Patient.jsx';
import Doctor from './pages/Doctor.jsx';
import Admin from './pages/Admin.jsx';

function Guard({ role, children }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  if (!user.roles.includes(role)) return <Navigate to={homeFor(user)} replace />;
  return children;
}

export default function App() {
  const { user, logout } = useAuth();
  return (
    <>
      <header className="nav">
        <Link to="/" className="brand">+ CityCare Hospital</Link>
        {user && (
          <div className="nav-right">
            <span className="muted">{user.username}</span>
            <button className="btn ghost" onClick={logout}>Log out</button>
          </div>
        )}
      </header>
      <main className="container">
        <Routes>
          <Route path="/" element={<Navigate to={homeFor(user)} replace />} />
          <Route path="/login" element={user ? <Navigate to={homeFor(user)} replace /> : <Login />} />
          <Route path="/signup" element={user ? <Navigate to={homeFor(user)} replace /> : <Signup />} />
          <Route path="/patient" element={<Guard role="PATIENT"><Patient /></Guard>} />
          <Route path="/doctor" element={<Guard role="DOCTOR"><Doctor /></Guard>} />
          <Route path="/admin" element={<Guard role="ADMIN"><Admin /></Guard>} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </>
  );
}
