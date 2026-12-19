import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import api from '../services/api';
import { useToast } from '../context/ToastContext';
import { errorMessage } from '../utils/errors';
import { addDays } from '../utils/format';

const blank = { title: '', description: '', category: '', priority: 'MEDIUM', status: 'TODO', startDate: '', dueDate: addDays(1), estimatedMinutes: '', actualMinutes: '' };

export default function TaskForm() {
  const { id } = useParams();
  const navigate = useNavigate();
  const notify = useToast();
  const [f, setF] = useState(blank);
  const [errs, setErrs] = useState({});
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    if (!id) return;
    api.get(`/api/tasks/${id}`).then((r) => setF({ ...blank, ...Object.fromEntries(Object.entries(r.data).map(([k, v]) => [k, v ?? ''])) }))
      .catch((e) => { notify(errorMessage(e), 'error'); navigate('/tasks'); });
  }, [id, navigate, notify]);

  const validate = () => {
    const e = {};
    if (!f.title.trim()) e.title = 'Title is required';
    if (!f.dueDate) e.dueDate = 'Due date is required';
    if (f.startDate && f.dueDate && f.startDate > f.dueDate) e.startDate = 'Start date must be on or before the due date';
    ['estimatedMinutes', 'actualMinutes'].forEach((k) => { if (f[k] !== '' && Number(f[k]) < 0) e[k] = 'Must be 0 or more'; });
    return e;
  };

  const submit = async (ev) => {
    ev.preventDefault();
    const e = validate(); setErrs(e);
    if (Object.keys(e).length) return;
    const body = { title: f.title, description: f.description || null, category: f.category || null, priority: f.priority, status: f.status,
      startDate: f.startDate || null, dueDate: f.dueDate,
      estimatedMinutes: f.estimatedMinutes === '' ? null : Number(f.estimatedMinutes),
      actualMinutes: f.actualMinutes === '' ? null : Number(f.actualMinutes) };
    setBusy(true);
    try {
      if (id) await api.put(`/api/tasks/${id}`, body); else await api.post('/api/tasks', body);
      notify(id ? 'Task updated' : 'Task created'); navigate('/tasks');
    } catch (x) { notify(errorMessage(x), 'error'); } finally { setBusy(false); }
  };
  const on = (k) => (e) => setF({ ...f, [k]: e.target.value });
  const Err = ({ k }) => errs[k] ? <small className="field-err" role="alert">{errs[k]}</small> : null;

  return (
    <form className="card form" onSubmit={submit} noValidate>
      <h1>{id ? 'Edit task' : 'New task'}</h1>
      <label>Title *<input value={f.title} onChange={on('title')} maxLength={200} /><Err k="title" /></label>
      <label>Description<textarea rows={4} value={f.description} onChange={on('description')} /></label>
      <div className="grid two">
        <label>Category<input value={f.category} onChange={on('category')} maxLength={60} placeholder="e.g. Study, Work" /></label>
        <label>Priority<select value={f.priority} onChange={on('priority')}><option>LOW</option><option>MEDIUM</option><option>HIGH</option></select></label>
        <label>Status<select value={f.status} onChange={on('status')}><option value="TODO">To do</option><option value="IN_PROGRESS">In progress</option><option value="COMPLETED">Completed</option></select></label>
        <label>Due date *<input type="date" value={f.dueDate} onChange={on('dueDate')} /><Err k="dueDate" /></label>
        <label>Start date<input type="date" value={f.startDate} onChange={on('startDate')} /><Err k="startDate" /></label>
        <label>Estimated minutes<input type="number" min="0" value={f.estimatedMinutes} onChange={on('estimatedMinutes')} /><Err k="estimatedMinutes" /></label>
        <label>Actual minutes<input type="number" min="0" value={f.actualMinutes} onChange={on('actualMinutes')} /><Err k="actualMinutes" /></label>
      </div>
      <div className="actions"><button className="btn" disabled={busy}>{busy ? 'Saving...' : 'Save task'}</button>
        <button type="button" className="btn ghost" onClick={() => navigate('/tasks')}>Cancel</button></div>
    </form>
  );
}
