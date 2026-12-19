import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import { useToast } from '../context/ToastContext';
import { errorMessage } from '../utils/errors';
import { PriorityBadge } from '../components/Badges';
import { Empty, Spinner } from '../components/Empty';

export default function Tasks() {
  const notify = useToast();
  const [tasks, setTasks] = useState(null);
  const [f, setF] = useState({ q: '', status: '', priority: '', category: '', sortBy: 'dueDate', direction: 'asc' });

  const load = useCallback(() => {
    const params = Object.fromEntries(Object.entries(f).filter(([, v]) => v !== ''));
    api.get('/api/tasks', { params }).then((r) => setTasks(r.data)).catch((e) => notify(errorMessage(e), 'error'));
  }, [f, notify]);
  useEffect(() => { const t = setTimeout(load, 250); return () => clearTimeout(t); }, [load]);

  const setStatus = async (t, status) => {
    try { await api.patch(`/api/tasks/${t.id}/status`, { status }); load(); } catch (e) { notify(errorMessage(e), 'error'); }
  };
  const remove = async (t) => {
    if (!window.confirm(`Delete "${t.title}"? This cannot be undone.`)) return;
    try { await api.delete(`/api/tasks/${t.id}`); notify('Task deleted'); load(); } catch (e) { notify(errorMessage(e), 'error'); }
  };
  const on = (k) => (e) => setF({ ...f, [k]: e.target.value });

  return (
    <>
      <div className="row"><h1>Tasks</h1><Link className="btn" to="/tasks/new">+ New task</Link></div>
      <div className="card filters">
        <input aria-label="Search by title" placeholder="Search title..." value={f.q} onChange={on('q')} />
        <select aria-label="Status" value={f.status} onChange={on('status')}>
          <option value="">All statuses</option><option value="TODO">To do</option><option value="IN_PROGRESS">In progress</option><option value="COMPLETED">Completed</option>
        </select>
        <select aria-label="Priority" value={f.priority} onChange={on('priority')}>
          <option value="">All priorities</option><option>LOW</option><option>MEDIUM</option><option>HIGH</option>
        </select>
        <input aria-label="Category" placeholder="Category" value={f.category} onChange={on('category')} />
        <select aria-label="Sort by" value={f.sortBy} onChange={on('sortBy')}>
          <option value="dueDate">Sort: due date</option><option value="priority">Sort: priority</option><option value="createdAt">Sort: created</option>
        </select>
        <select aria-label="Direction" value={f.direction} onChange={on('direction')}>
          <option value="asc">Ascending</option><option value="desc">Descending</option>
        </select>
      </div>
      {!tasks ? <Spinner /> : tasks.length === 0 ? (
        <Empty title="No tasks found">Try different filters or <Link to="/tasks/new">create a task</Link>.</Empty>
      ) : (
        <div className="task-list">
          {tasks.map((t) => (
            <div key={t.id} className={`card task ${t.status === 'COMPLETED' ? 'done' : ''}`}>
              <div>
                <Link to={`/tasks/${t.id}`}><strong>{t.title}</strong></Link>
                <div className="meta">
                  <PriorityBadge value={t.priority} />
                  {t.category && <span className="badge">{t.category}</span>}
                  <span className={t.overdue ? 'overdue' : ''}>Due {t.dueDate}{t.overdue ? ' (overdue)' : ''}</span>
                </div>
              </div>
              <div className="actions">
                <select aria-label={`Status of ${t.title}`} value={t.status} onChange={(e) => setStatus(t, e.target.value)}>
                  <option value="TODO">To do</option><option value="IN_PROGRESS">In progress</option><option value="COMPLETED">Completed</option>
                </select>
                <Link className="btn ghost" to={`/tasks/${t.id}/edit`}>Edit</Link>
                <button className="btn danger" onClick={() => remove(t)}>Delete</button>
              </div>
            </div>
          ))}
        </div>
      )}
    </>
  );
}
