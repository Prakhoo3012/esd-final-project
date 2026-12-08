import { useEffect, useState } from 'react';
import { getMe, logout, loginUrl } from './api.js';
import EmployeeAdmin from './components/EmployeeAdmin.jsx';
import MyProfile from './components/MyProfile.jsx';

export default function App() {
  const [me, setMe] = useState(undefined); // undefined = loading, null = logged out
  const loginFailed = new URLSearchParams(window.location.search).get('error');

  useEffect(() => {
    getMe().then(setMe).catch(() => setMe(null));
  }, []);

  const doLogout = async () => {
    try { await logout(); } finally { setMe(null); window.history.replaceState({}, '', '/'); }
  };

  if (me === undefined) return <div className="center">Loading...</div>;

  if (me === null) {
    return (
      <div className="center card login">
        <h1>Academic ERP</h1>
        <p>Employee Management</p>
        {loginFailed && <div className="alert error">Google sign-in failed. Please try again.</div>}
        <a className="btn primary" href={loginUrl}>Sign in with Google</a>
      </div>
    );
  }

  return (
    <div className="app">
      <header>
        <h2>Academic ERP - Employees</h2>
        <div className="who">
          {me.picture && <img src={me.picture} alt="" referrerPolicy="no-referrer" />}
          <span>{me.name} <small>({me.email})</small></span>
          <span className={`badge ${me.role === 'ADMIN' ? 'admin' : 'user'}`}>{me.role}</span>
          <button className="btn" onClick={doLogout}>Logout</button>
        </div>
      </header>
      <main>{me.role === 'ADMIN' ? <EmployeeAdmin /> : <MyProfile />}</main>
    </div>
  );
}
