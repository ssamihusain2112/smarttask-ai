import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import api from '../services/api';
import { useToast } from '../context/ToastContext';
import { errorMessage } from '../utils/errors';
import { PriorityBadge, StatusBadge } from '../components/Badges';
import { Spinner } from '../components/Empty';
import { mins } from '../utils/format';

export default function TaskDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const notify = useToast();
  const [t, setT] = useState(null);

  useEffect(() => { api.get(`/api/tasks/${id}`).then((r) => setT(r.data)).catch((e) => { notify(errorMessage(e), 'error'); navigate('/tasks'); }); }, [id, navigate, notify]);

  const setStatus = async (status) => { try { setT((await api.patch(`/api/tasks/${id}/status`, { status })).data); notify('Status updated'); } catch (e) { notify(errorMessage(e), 'error'); } };
  const remove = async () => {
    if (!window.confirm('Delete this task? This cannot be undone.')) return;
    try { await api.delete(`/api/tasks/${id}`); notify('Task deleted'); navigate('/tasks'); } catch (e) { notify(errorMessage(e), 'error'); }
  };
  if (!t) return <Spinner />;
  return (
    <div className="card">
      <h1>{t.title}</h1>
      <div className="meta"><StatusBadge value={t.status} /> <PriorityBadge value={t.priority} /> {t.category && <span className="badge">{t.category}</span>} {t.overdue && <span className="badge st-OVERDUE">Overdue</span>}</div>
      <p>{t.description || <span className="muted">No description.</span>}</p>
      <dl className="facts">
        <dt>Start</dt><dd>{t.startDate || '-'}</dd><dt>Due</dt><dd>{t.dueDate}</dd>
        <dt>Estimated</dt><dd>{mins(t.estimatedMinutes) || '-'}</dd><dt>Actual</dt><dd>{mins(t.actualMinutes) || '-'}</dd>
        <dt>Created</dt><dd>{new Date(t.createdAt).toLocaleString()}</dd><dt>Updated</dt><dd>{new Date(t.updatedAt).toLocaleString()}</dd>
      </dl>
      <div className="actions">
        {t.status !== 'COMPLETED' ? <button className="btn" onClick={() => setStatus('COMPLETED')}>Mark completed</button> : <button className="btn ghost" onClick={() => setStatus('TODO')}>Mark pending</button>}
        {t.status === 'TODO' && <button className="btn ghost" onClick={() => setStatus('IN_PROGRESS')}>Start</button>}
        <Link className="btn ghost" to={`/tasks/${t.id}/edit`}>Edit</Link>
        <button className="btn danger" onClick={remove}>Delete</button>
      </div>
    </div>
  );
}
