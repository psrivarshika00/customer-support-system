const CATEGORY_LABELS = {
  BILLING: 'Billing',
  TECHNICAL: 'Technical',
  GENERAL: 'General',
  OTHER: 'Other',
}

export default function CategoryBadge({ category }) {
  return (
    <span className="inline-block rounded px-2 py-0.5 text-xs font-medium bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300">
      {CATEGORY_LABELS[category] ?? category}
    </span>
  )
}

export { CATEGORY_LABELS }
