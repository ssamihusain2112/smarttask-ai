export const today = () => new Date().toISOString().slice(0, 10);
export const addDays = (n) => { const d = new Date(); d.setDate(d.getDate() + n); return d.toISOString().slice(0, 10); };
export const label = (s) => (s || '').replace('_', ' ').toLowerCase().replace(/^./, (c) => c.toUpperCase());
export const mins = (m) => (m == null ? '' : m >= 60 ? `${Math.floor(m / 60)}h ${m % 60 ? (m % 60) + 'm' : ''}`.trim() : `${m}m`);
