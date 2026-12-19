import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import { useToast } from '../context/ToastContext';
import { errorMessage } from '../utils/errors';
import { PriorityBadge } from '../components/Badges';
import { Empty, Spinner } from '../components/Empty';
import { mins } from '../utils/format';

export default function StudyPlans() {
  const notify = useToast();
  const [plans, setPlans] = useState(null);
  useEffect(() => { api.get('/api/study-plans').then((r) => setPlans(r.data)).catch((e) => notify(errorMessage(e), 'error')); }, [notify]);

  const toPayload = (p) => ({ title: p.title, goal: p.goal, hoursPerDay: p.hoursPerDay, days: p.days,
    items: p.items.map(({ dayNumber, title, description, durationMinutes, priority, completed }) => ({ dayNumber, title, description, durationMinutes, priority, completed })) });

  const toggle = async (p, itemId) => {
    const next = { ...p, items: p.items.map((i) => (i.id === itemId ? { ...i, completed: !i.completed } : i)) };
    try { const saved = (await api.put(`/api/study-plans/${p.id}`, toPayload(next))).data; setPlans(plans.map((x) => (x.id === p.id ? saved : x))); }
    catch (e) { notify(errorMessage(e), 'error'); }
  };
  const rename = async (p) => {
    const title = window.prompt('Plan title', p.title);
    if (!title || !title.trim()) return;
    try { const saved = (await api.put(`/api/study-plans/${p.id}`, { ...toPayload(p), title })).data; setPlans(plans.map((x) => (x.id === p.id ? saved : x))); notify('Plan updated'); }
    catch (e) { notify(errorMessage(e), 'error'); }
  };
  const remove = async (p) => {
    if (!window.confirm(`Delete study plan "${p.title}"?`)) return;
    try { await api.delete(`/api/study-plans/${p.id}`); setPlans(plans.filter((x) => x.id !== p.id)); notify('Plan deleted'); } catch (e) { notify(errorMessage(e), 'error'); }
  };

  if (!plans) return <Spinner />;
  return (
    <>
      <div className="row"><h1>My study plans</h1><Link className="btn" to="/ai/study-planner">+ New plan</Link></div>
      {plans.length === 0 ? <Empty title="No saved plans">Generate one in the <Link to="/ai/study-planner">study planner</Link>.</Empty> : plans.map((p) => {
        const done = p.items.filter((i) => i.completed).length;
        const pct = p.items.length ? Math.round((done * 100) / p.items.length) : 0;
        return (
          <div className="card" key={p.id}>
            <div className="row"><h3>{p.title}</h3>
              <div className="actions"><button className="btn ghost" onClick={() => rename(p)}>Rename</button><button className="btn danger" onClick={() => remove(p)}>Delete</button></div></div>
            <div className="progress"><div style={{ width: `${pct}%` }} /></div>
            <small className="muted">{done} of {p.items.length} items complete ({pct}%)</small>
            <ul className="review">{p.items.map((i) => (
              <li key={i.id}><label><input type="checkbox" checked={i.completed} onChange={() => toggle(p, i.id)} />
                <span className={i.completed ? 'struck' : ''}><strong>Day {i.dayNumber}: {i.title}</strong><small>{i.description}</small></span></label>
                <span className="meta"><PriorityBadge value={i.priority} /> {mins(i.durationMinutes)}</span></li>
            ))}</ul>
          </div>
        );
      })}
    </>
  );
}
