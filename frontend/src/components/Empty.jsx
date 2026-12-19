export const Empty = ({ title, children }) => <div className="empty"><strong>{title}</strong><p>{children}</p></div>;
export const Spinner = () => <div className="loading" aria-busy="true">Loading...</div>;
