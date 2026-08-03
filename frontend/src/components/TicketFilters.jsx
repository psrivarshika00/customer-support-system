import { STATUS_LABELS } from './StatusBadge'
import { CATEGORY_LABELS } from './CategoryBadge'

export default function TicketFilters({ status, category, onStatusChange, onCategoryChange }) {
  const hasFilters = Boolean(status || category)

  return (
    <div className="flex items-center gap-3">
      <select
        value={status ?? ''}
        onChange={(e) => onStatusChange(e.target.value || null)}
        className="border border-gray-200 dark:border-gray-700 rounded px-3 py-2 text-gray-900 dark:text-gray-100 dark:bg-gray-800"
      >
        <option value="">All statuses</option>
        {Object.entries(STATUS_LABELS).map(([value, label]) => (
          <option key={value} value={value}>{label}</option>
        ))}
      </select>

      <select
        value={category ?? ''}
        onChange={(e) => onCategoryChange(e.target.value || null)}
        className="border border-gray-200 dark:border-gray-700 rounded px-3 py-2 text-gray-900 dark:text-gray-100 dark:bg-gray-800"
      >
        <option value="">All categories</option>
        {Object.entries(CATEGORY_LABELS).map(([value, label]) => (
          <option key={value} value={value}>{label}</option>
        ))}
      </select>

      {hasFilters && (
        <button
          type="button"
          onClick={() => {
            onStatusChange(null)
            onCategoryChange(null)
          }}
          className="text-gray-500 dark:text-gray-400 hover:text-gray-900 dark:hover:text-gray-100 text-sm"
        >
          Clear filters
        </button>
      )}
    </div>
  )
}
