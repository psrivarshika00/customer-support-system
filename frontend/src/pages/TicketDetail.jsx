import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import * as ticketsApi from '../api/tickets'
import { STATUS_LABELS } from '../components/StatusBadge'
import { CATEGORY_LABELS } from '../components/CategoryBadge'
import ThreadMessage from '../components/ThreadMessage'
import ReplyForm from '../components/ReplyForm'

export default function TicketDetail() {
  const { id } = useParams()
  const [ticket, setTicket] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError(null)
    ticketsApi.get(id)
      .then((data) => {
        if (!cancelled) setTicket(data)
      })
      .catch(() => {
        if (!cancelled) setError('Failed to load ticket')
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => { cancelled = true }
  }, [id])

  async function handleStatusChange(e) {
    const updated = await ticketsApi.updateStatus(id, e.target.value)
    setTicket(updated)
  }

  async function handleCategoryChange(e) {
    const updated = await ticketsApi.updateCategory(id, e.target.value)
    setTicket(updated)
  }

  async function handleReply(body) {
    const message = await ticketsApi.reply(id, body)
    setTicket((prev) => ({ ...prev, messages: [...prev.messages, message] }))
  }

  if (loading) return <p className="text-gray-500 dark:text-gray-400">Loading...</p>
  if (error) return <p className="text-sm text-red-600 dark:text-red-400">{error}</p>
  if (!ticket) return null

  return (
    <div className="space-y-4">
      <Link to="/tickets" className="text-sm text-blue-600 dark:text-blue-400 hover:underline">
        &larr; Back to Tickets
      </Link>

      <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded p-6 space-y-4">
        <div className="flex items-start justify-between">
          <div>
            <h2 className="text-xl font-semibold">{ticket.subject}</h2>
            <p className="text-gray-500 dark:text-gray-400 text-sm">{ticket.customerEmail}</p>
          </div>
          <div className="flex items-center gap-3">
            <select
              value={ticket.status}
              onChange={handleStatusChange}
              className="border border-gray-200 dark:border-gray-700 rounded px-3 py-2 text-gray-900 dark:text-gray-100 dark:bg-gray-800"
            >
              {Object.entries(STATUS_LABELS).map(([value, label]) => (
                <option key={value} value={value}>{label}</option>
              ))}
            </select>
            <select
              value={ticket.category}
              onChange={handleCategoryChange}
              className="border border-gray-200 dark:border-gray-700 rounded px-3 py-2 text-gray-900 dark:text-gray-100 dark:bg-gray-800"
            >
              {Object.entries(CATEGORY_LABELS).map(([value, label]) => (
                <option key={value} value={value}>{label}</option>
              ))}
            </select>
          </div>
        </div>

        <div className="space-y-3">
          {ticket.messages.map((message) => (
            <ThreadMessage key={message.id} {...message} />
          ))}
        </div>

        <ReplyForm onSubmit={handleReply} />
      </div>
    </div>
  )
}
