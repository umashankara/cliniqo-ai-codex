import clsx from 'clsx';
import { AppointmentStatus } from '../../types/api';

const styles: Record<AppointmentStatus, string> = {
  SCHEDULED: 'bg-primary-50 text-primary-700',
  COMPLETED: 'bg-success-50 text-success-700',
  CANCELLED: 'bg-error-50 text-error-700',
  NO_SHOW: 'bg-warning-50 text-warning-700',
  RESCHEDULED: 'bg-secondary-50 text-secondary-700',
};

export function StatusBadge({ status }: { status: AppointmentStatus }) {
  return (
    <span className={clsx('inline-flex rounded px-2 py-1 text-xs font-medium', styles[status])}>
      {status.replace('_', ' ')}
    </span>
  );
}
