import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import * as ticketsApi from '../api/tickets'
import StatusBadge from '../components/StatusBadge'
import CategoryBadge from '../components/CategoryBadge'
import TicketFilters from '../components/TicketFilters'

export default function Tickets() {
  const [searchParams, setSearchParams] = useSearchParams()
  const status = searchParams.get('status')
  const category = searchParams.get('category')

  const [tickets, setTickets] = useState([])
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError(null)
    ticketsApi.list({ status, category, page })
      .then((data) => {
        if (cancelled) return
        setTickets(data.content)
        setTotalPages(data.totalPages)
      })
      .catch(() => {
        if (!cancelled) setError('Failed to load tickets')
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => { cancelled = true }
  }, [status, category, page])

  useEffect(() => {
    setPage(0)
  }, [status, category])

  function handleStatusChange(value) {
    setSearchParams((params) => {
      const next = new URLSearchParams(params)
      if (value) next.set('status', value)
      else next.delete('status')
      return next
    })
  }

  function handleCategoryChange(value) {
    setSearchParams((params) => {
      const next = new URLSearchParams(params)
      if (value) next.set('category', value)
      else next.delete('category')
      return next
    })
  }

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h2 className="text-xl font-semibold">Tickets</h2>
        <TicketFilters
          status={status}
          category={category}
          onStatusChange={handleStatusChange}
          onCategoryChange={handleCategoryChange}
        />
      </div>

      {error && <p className="text-sm text-red-600 dark:text-red-400">{error}</p>}

      {!error && loading && <p className="text-gray-500 dark:text-gray-400">Loading...</p>}

      {!error && !loading && tickets.length === 0 && (
        <p className="text-gray-500 dark:text-gray-400">No tickets found.</p>
      )}

      {!error && !loading && tickets.length > 0 && (
        <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded overflow-hidden">
          <table className="w-full text-left">
            <thead className="bg-gray-50 dark:bg-gray-900 text-sm text-gray-500 dark:text-gray-400">
              <tr>
                <th className="px-4 py-2">Subject</th>
                <th className="px-4 py-2">Customer</th>
                <th className="px-4 py-2">Status</th>
                <th className="px-4 py-2">Category</th>
                <th className="px-4 py-2">Created</th>
              </tr>
            </thead>
            <tbody>
              {tickets.map((ticket) => (
                <tr key={ticket.id} className="border-t border-gray-200 dark:border-gray-700">
                  <td className="px-4 py-2">
                    <Link to={`/tickets/${ticket.id}`} className="text-blue-600 dark:text-blue-400 hover:underline">
                      {ticket.subject}
                    </Link>
                  </td>
                  <td className="px-4 py-2 text-gray-500 dark:text-gray-400">{ticket.customerEmail}</td>
                  <td className="px-4 py-2"><StatusBadge status={ticket.status} /></td>
                  <td className="px-4 py-2"><CategoryBadge category={ticket.category} /></td>
                  <td className="px-4 py-2 text-gray-500 dark:text-gray-400">{new Date(ticket.createdAt).toLocaleString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {totalPages > 1 && (
        <div className="flex items-center gap-3">
          <button
            type="button"
            disabled={page === 0}
            onClick={() => setPage((p) => p - 1)}
            className="rounded bg-blue-600 px-4 py-2 text-white hover:bg-blue-700 disabled:opacity-50"
          >
            Prev
          </button>
          <span className="text-sm text-gray-500 dark:text-gray-400">Page {page + 1} of {totalPages}</span>
          <button
            type="button"
            disabled={page >= totalPages - 1}
            onClick={() => setPage((p) => p + 1)}
            className="rounded bg-blue-600 px-4 py-2 text-white hover:bg-blue-700 disabled:opacity-50"
          >
            Next
          </button>
        </div>
      )}
    </div>
  )
}
