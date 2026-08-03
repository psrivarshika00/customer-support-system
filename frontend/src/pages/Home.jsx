import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import * as ticketsApi from '../api/tickets'
import StatTile from '../components/StatTile'
import StatusBarChart from '../components/StatusBarChart'
import CategoryPieChart from '../components/CategoryPieChart'

const RESOLVED_STATUSES = new Set(['RESOLVED', 'AUTO_RESOLVED'])
const CLOSED_STATUSES = new Set(['RESOLVED', 'CLOSED', 'AUTO_RESOLVED'])

export default function Home() {
  const navigate = useNavigate()
  const [stats, setStats] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    let cancelled = false
    ticketsApi.getStats()
      .then((data) => {
        if (!cancelled) setStats(data)
      })
      .catch(() => {
        if (!cancelled) setError('Failed to load dashboard')
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => { cancelled = true }
  }, [])

  if (loading) return <p className="text-gray-500 dark:text-gray-400">Loading...</p>
  if (error) return <p className="text-sm text-red-600 dark:text-red-400">{error}</p>
  if (!stats) return null

  const escalated = stats.byStatus.find((entry) => entry.status === 'ESCALATED')?.count ?? 0
  const resolved = stats.byStatus
    .filter((entry) => RESOLVED_STATUSES.has(entry.status))
    .reduce((sum, entry) => sum + entry.count, 0)
  const open = stats.byStatus
    .filter((entry) => !CLOSED_STATUSES.has(entry.status))
    .reduce((sum, entry) => sum + entry.count, 0)

  return (
    <div className="space-y-6">
      <h2 className="text-xl font-semibold">Dashboard</h2>

      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        <StatTile label="Total Tickets" value={stats.totalTickets} />
        <StatTile label="Open" value={open} />
        <StatTile label="Escalated" value={escalated} />
        <StatTile label="Resolved" value={resolved} />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded p-6">
          <h3 className="text-sm font-medium text-gray-900 dark:text-gray-100 mb-2">Tickets by Status</h3>
          <StatusBarChart
            data={stats.byStatus}
            onStatusClick={(status) => navigate(`/tickets?status=${status}`)}
          />
        </div>
        <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded p-6">
          <h3 className="text-sm font-medium text-gray-900 dark:text-gray-100 mb-2">Tickets by Category</h3>
          <CategoryPieChart
            data={stats.byCategory}
            onCategoryClick={(category) => navigate(`/tickets?category=${category}`)}
          />
        </div>
      </div>
    </div>
  )
}
