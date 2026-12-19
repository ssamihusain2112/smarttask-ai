import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const links = [
  ['/', 'Dashboard'], ['/tasks', 'Tasks'], ['/ai/breakdown', 'AI Breakdown'],
  ['/ai/study-planner', 'Study Planner'], ['/study-plans', 'My Plans'], ['/profile', 'Profile'],
];

export default function AppLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  return (
    <div className="shell">
      <aside className="sidebar">
        <div className="brand">SmartTask <span>AI</span></div>
        <nav aria-label="Main navigation">
          {links.map(([to, text]) => <NavLink key={to} to={to} end={to === '/'}>{text}</NavLink>)}
        </nav>
        <div className="sidebar-foot">
          <small>{user?.name}</small>
          <button className="btn ghost" onClick={() => { logout(); navigate('/login'); }}>Log out</button>
        </div>
      </aside>
      <main className="content"><Outlet /></main>
    </div>
  );
}
