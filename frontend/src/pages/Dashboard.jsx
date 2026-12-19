import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { errorMessage } from '../utils/errors';
import { PriorityBadge, StatusBadge } from '../components/Badges';
import { Empty, Spinner } from '../components/Empty';

const Stat = ({ title, value, tone }) => <div className={`card stat ${tone || ''}`}><small>{title}</small><strong>{value}</strong></div>;

export default function Dashboard() {
  const { user } = useAuth();
  const [s, setS] = useState(null);
  const [week, setWeek] = useState([]);
  const [err, setErr] = useState('');

  useEffect(() => {
    Promise.all([api.get('/api/dashboard/summary'), api.get('/api/dashboard/weekly-productivity')])
      .then(([a, b]) => { setS(a.data); setWeek(b.data); })
      .catch((e) => setErr(errorMessage(e)));
  }, []);

  if (err) return <div className="banner err">{err}</div>;
  if (!s) return <Spinner />;
  const max = Math.max(1, ...week.flatMap((d) => [d.created, d.completed]));
  const todayDone = week.length ? week[week.length - 1].completed : 0;
  const weekDone = week.reduce((a, d) => a + d.completed, 0);

  return (
    <>
      <h1>Hello, {user.name.split(' ')[0]}</h1>
      <p className="muted">Today: {todayDone} of your {user.dailyGoal}-task daily goal completed.</p>
      <div className="grid stats">
        <Stat title="Total tasks" value={s.total} />
        <Stat title="Pending" value={s.pending} />
        <Stat title="In progress" value={s.inProgress} />
        <Stat title="Completed" value={s.completed} tone="good" />
        <Stat title="Overdue" value={s.overdue} tone={s.overdue ? 'bad' : ''} />
      </div>
      <div className="card">
        <div className="row"><strong>Completion</strong><span>{s.completionPercentage}%</span></div>
        <div className="progress" role="progressbar" aria-valuenow={s.completionPercentage} aria-valuemin="0" aria-valuemax="100">
          <div style={{ width: `${s.completionPercentage}%` }} />
        </div>
      </div>
      <div className="grid two">
        <div className="card">
          <h3>Weekly productivity <small className="muted">({weekDone} completed in 7 days)</small></h3>
          <div className="bars">
            {week.map((d) => (
              <div key={d.date} className="bar-col" title={`${d.date}: ${d.created} created, ${d.completed} completed`}>
                <div className="bar-pair">
                  <div className="bar created" style={{ height: `${(d.created / max) * 100}%` }} />
                  <div className="bar done" style={{ height: `${(d.completed / max) * 100}%` }} />
                </div>
                <small>{new Date(d.date + 'T00:00').toLocaleDateString(undefined, { weekday: 'short' })}</small>
              </div>
            ))}
          </div>
          <small className="muted"><span className="dot created" /> Created <span className="dot done" /> Completed</small>
        </div>
        <div className="card">
          <h3>Due in the next 7 days</h3>
          {s.upcoming.length === 0 ? <Empty title="Nothing due soon">You are all caught up.</Empty> : (
            <ul className="list">{s.upcoming.map((t) => (
              <li key={t.id}><Link to={`/tasks/${t.id}`}>{t.title}</Link><span className="meta"><PriorityBadge value={t.priority} /> {t.dueDate}</span></li>
            ))}</ul>
          )}
        </div>
      </div>
      <div className="card">
        <h3>Recent tasks</h3>
        {s.recent.length === 0 ? <Empty title="No tasks yet"><Link to="/tasks/new">Create your first task</Link> or <Link to="/ai/breakdown">let AI break down a goal</Link>.</Empty> : (
          <ul className="list">{s.recent.map((t) => (
            <li key={t.id}><Link to={`/tasks/${t.id}`}>{t.title}</Link><span className="meta"><StatusBadge value={t.status} /> {t.overdue && <span className="badge st-OVERDUE">Overdue</span>}</span></li>
          ))}</ul>
        )}
      </div>
    </>
  );
}
