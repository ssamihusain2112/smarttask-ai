import { label } from '../utils/format';
export const PriorityBadge = ({ value }) => <span className={`badge pr-${value}`}>{label(value)}</span>;
export const StatusBadge = ({ value }) => <span className={`badge st-${value}`}>{label(value)}</span>;
