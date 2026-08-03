const SENDER_LABELS = {
  ADMIN: 'Admin',
  AI: 'AI Assistant',
  CUSTOMER: 'Customer',
}

const SENDER_BUBBLE_STYLES = {
  ADMIN: 'bg-blue-50 dark:bg-blue-950',
  AI: 'bg-purple-50 dark:bg-purple-950',
  CUSTOMER: 'bg-gray-100 dark:bg-gray-700',
}

export default function ThreadMessage({ sender, body, createdAt }) {
  const isFromSupport = sender === 'ADMIN' || sender === 'AI'

  return (
    <div className={`flex ${isFromSupport ? 'justify-end' : 'justify-start'}`}>
      <div
        className={`max-w-lg rounded p-3 space-y-1 ${SENDER_BUBBLE_STYLES[sender] ?? SENDER_BUBBLE_STYLES.CUSTOMER}`}
      >
        <div className="flex items-center justify-between gap-4 text-xs text-gray-500 dark:text-gray-400">
          <span className="font-medium">{SENDER_LABELS[sender] ?? 'Customer'}</span>
          <span>{new Date(createdAt).toLocaleString()}</span>
        </div>
        <p className="text-gray-900 dark:text-gray-100 whitespace-pre-wrap">{body}</p>
      </div>
    </div>
  )
}
