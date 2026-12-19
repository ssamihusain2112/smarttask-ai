import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import { useToast } from '../context/ToastContext';
import { errorMessage } from '../utils/errors';
import PlanReview from '../components/PlanReview';

export default function StudyPlanner() {
  const notify = useToast();
  const navigate = useNavigate();
  const [f, setF] = useState({ goal: '', hoursPerDay: 2, days: 7, topics: '', schedule: '' });
  const [result, setResult] = useState(null);
  const [selected, setSelected] = useState([]);
  const [title, setTitle] = useState('');
  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState('');
  const on = (k) => (e) => setF({ ...f, [k]: e.target.value });

  const generate = async (e) => {
    e.preventDefault();
    if (!f.goal.trim()) return setErr('Enter your learning goal');
    if (!(Number(f.hoursPerDay) >= 0.5)) return setErr('Study time must be at least 0.5 hours per day');
    if (!(Number(f.days) >= 1)) return setErr('Enter at least 1 day');
    setBusy(true); setErr(''); setResult(null);
    try {
      const r = (await api.post('/api/ai/study-plan', { goal: f.goal, hoursPerDay: Number(f.hoursPerDay), days: Number(f.days),
        topics: f.topics || null, schedule: f.schedule || null })).data;
      setResult(r); setSelected(r.items.map((_, i) => i)); setTitle(f.goal.slice(0, 60));
    } catch (x) { setErr(errorMessage(x)); } finally { setBusy(false); }
  };

  const save = async () => {
    setBusy(true);
    try {
      await api.post('/api/study-plans', { title: title || 'Study plan', goal: f.goal, hoursPerDay: Number(f.hoursPerDay), days: Number(f.days),
        items: selected.map((i) => ({ ...result.items[i], completed: false })) });
      notify('Study plan saved'); navigate('/study-plans');
    } catch (x) { notify(errorMessage(x), 'error'); } finally { setBusy(false); }
  };

  return (
    <>
      <h1>AI study planner</h1>
      <form className="card form" onSubmit={generate}>
        <label>Learning goal *<input value={f.goal} onChange={on('goal')} placeholder="Prepare for a Java interview" maxLength={1000} /></label>
        <div className="grid two">
          <label>Study hours per day<input type="number" step="0.5" min="0.5" max="16" value={f.hoursPerDay} onChange={on('hoursPerDay')} /></label>
          <label>Number of days<input type="number" min="1" max="60" value={f.days} onChange={on('days')} /></label>
        </div>
        <label>Topics (comma separated)<input value={f.topics} onChange={on('topics')} placeholder="Collections, Spring Boot, SQL" /></label>
        <label>Preferred schedule<input value={f.schedule} onChange={on('schedule')} placeholder="Evenings, weekends lighter" /></label>
        <div className="actions"><button className="btn" disabled={busy}>{busy ? 'Working...' : 'Generate plan'}</button></div>
      </form>
      {err && <div className="banner err" role="alert">{err}</div>}
      {result && (<>
        <PlanReview result={result} selected={selected} setSelected={setSelected} />
        <div className="card form"><label>Plan title<input value={title} onChange={(e) => setTitle(e.target.value)} maxLength={200} /></label>
          <div className="actions"><button className="btn" disabled={busy || !selected.length} onClick={save}>Save study plan</button></div></div>
      </>)}
    </>
  );
}
