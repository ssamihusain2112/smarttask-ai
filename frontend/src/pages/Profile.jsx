import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { errorMessage } from '../utils/errors';

export default function Profile() {
  const { user, setUser, logout } = useAuth();
  const notify = useToast();
  const navigate = useNavigate();
  const [p, setP] = useState({ name: user.name, dailyGoal: user.dailyGoal });
  const [pw, setPw] = useState({ currentPassword: '', newPassword: '' });

  const saveProfile = async (e) => {
    e.preventDefault();
    if (!p.name.trim()) return notify('Name is required', 'error');
    try { setUser((await api.put('/api/users/me', { name: p.name, dailyGoal: Number(p.dailyGoal) })).data); notify('Profile updated'); }
    catch (x) { notify(errorMessage(x), 'error'); }
  };
  const changePw = async (e) => {
    e.preventDefault();
    if (pw.newPassword.length < 8) return notify('New password must be at least 8 characters', 'error');
    try { await api.put('/api/users/me/password', pw); setPw({ currentPassword: '', newPassword: '' }); notify('Password changed'); }
    catch (x) { notify(errorMessage(x), 'error'); }
  };

  return (
    <>
      <h1>Profile &amp; settings</h1>
      <form className="card form" onSubmit={saveProfile}>
        <h3>Profile</h3>
        <label>Email<input value={user.email} disabled /></label>
        <label>Name<input value={p.name} onChange={(e) => setP({ ...p, name: e.target.value })} maxLength={100} /></label>
        <label>Daily task goal<input type="number" min="1" max="50" value={p.dailyGoal} onChange={(e) => setP({ ...p, dailyGoal: e.target.value })} /></label>
        <div className="actions"><button className="btn">Save profile</button></div>
      </form>
      <form className="card form" onSubmit={changePw}>
        <h3>Change password</h3>
        <label>Current password<input type="password" autoComplete="current-password" value={pw.currentPassword} onChange={(e) => setPw({ ...pw, currentPassword: e.target.value })} /></label>
        <label>New password<input type="password" autoComplete="new-password" value={pw.newPassword} onChange={(e) => setPw({ ...pw, newPassword: e.target.value })} /></label>
        <div className="actions"><button className="btn">Change password</button></div>
      </form>
      <div className="card"><button className="btn danger" onClick={() => { logout(); navigate('/login'); }}>Log out</button></div>
    </>
  );
}
