import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import { useToast } from '../context/ToastContext';
import { errorMessage } from '../utils/errors';
import { addDays } from '../utils/format';
import PlanReview from '../components/PlanReview';

export default function AiBreakdown() {
  const notify = useToast();
  const navigate = useNavigate();
  const [goal, setGoal] = useState('');
  const [result, setResult] = useState(null);
  const [selected, setSelected] = useState([]);
  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState('');

  const generate = async (e) => {
    e.preventDefault();
    if (!goal.trim()) return setErr('Describe your goal first');
    setBusy(true); setErr(''); setResult(null);
    try {
      const r = (await api.post('/api/ai/breakdown', { goal })).data;
      setResult(r); setSelected(r.items.map((_, i) => i));
    } catch (x) { setErr(errorMessage(x)); } finally { setBusy(false); }
  };

  const save = async () => {
    setBusy(true);
    try {
      for (const i of selected) {
        const it = result.items[i];
        await api.post('/api/tasks', { title: it.title, description: it.description, category: 'AI plan', priority: it.priority,
          status: 'TODO', dueDate: addDays(it.dayNumber - 1), estimatedMinutes: it.durationMinutes });
      }
      notify(`${selected.length} task(s) saved`); navigate('/tasks');
    } catch (x) { notify(errorMessage(x), 'error'); } finally { setBusy(false); }
  };

  return (
    <>
      <h1>AI task breakdown</h1>
      <form className="card form" onSubmit={generate}>
        <label>What do you want to achieve?
          <textarea rows={3} value={goal} onChange={(e) => setGoal(e.target.value)} placeholder="I want to prepare for my Java interview in seven days." maxLength={1000} /></label>
        <div className="actions"><button className="btn" disabled={busy}>{busy ? 'Working...' : 'Generate breakdown'}</button></div>
      </form>
      {err && <div className="banner err" role="alert">{err}</div>}
      {result && (<>
        <PlanReview result={result} selected={selected} setSelected={setSelected} />
        <div className="actions"><button className="btn" disabled={busy || !selected.length} onClick={save}>Save {selected.length} selected as tasks</button></div>
      </>)}
    </>
  );
}
