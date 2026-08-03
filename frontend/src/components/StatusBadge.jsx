const STATUS_STYLES = {
  NEW: 'bg-blue-50 dark:bg-blue-950 text-blue-700 dark:text-blue-300',
  AUTO_RESOLVED: 'bg-green-50 dark:bg-green-950 text-green-700 dark:text-green-300',
  ESCALATED: 'bg-red-50 dark:bg-red-950 text-red-700 dark:text-red-300',
  IN_PROGRESS: 'bg-blue-50 dark:bg-blue-950 text-blue-700 dark:text-blue-300',
  WAITING_ON_CUSTOMER: 'bg-yellow-50 dark:bg-yellow-950 text-yellow-700 dark:text-yellow-300',
  RESOLVED: 'bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300',
  CLOSED: 'bg-gray-100 dark:bg-gray-700 text-gray-500 dark:text-gray-400',
  REOPENED: 'bg-orange-50 dark:bg-orange-950 text-orange-700 dark:text-orange-300',
}

const STATUS_LABELS = {
  NEW: 'New',
  AUTO_RESOLVED: 'Auto-Resolved',
  ESCALATED: 'Escalated',
  IN_PROGRESS: 'In Progress',
  WAITING_ON_CUSTOMER: 'Waiting on Customer',
  RESOLVED: 'Resolved',
  CLOSED: 'Closed',
  REOPENED: 'Reopened',
}

export default function StatusBadge({ status }) {
  return (
    <span className={`inline-block rounded px-2 py-0.5 text-xs font-medium ${STATUS_STYLES[status] ?? 'bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300'}`}>
      {STATUS_LABELS[status] ?? status}
    </span>
  )
}

export { STATUS_LABELS }
