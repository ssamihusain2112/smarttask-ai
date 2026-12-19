/** Turns an Axios error into a readable message (and per-field messages if the server sent them). */
export function errorMessage(e) {
  if (!e.response) return 'Cannot reach the server. Is the backend running?';
  const d = e.response.data;
  if (d?.details && Object.keys(d.details).length) {
    return Object.entries(d.details).map(([f, m]) => `${f}: ${m}`).join('; ');
  }
  return d?.message || `Request failed (${e.response.status})`;
}
