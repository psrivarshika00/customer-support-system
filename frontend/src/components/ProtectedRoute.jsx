import { Navigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function ProtectedRoute({ children }) {
  const { status } = useAuth()

  if (status === 'loading') {
    return <div className="p-6 min-h-screen bg-gray-50 dark:bg-gray-900 text-gray-500 dark:text-gray-400">Loading...</div>
  }

  if (status === 'unauthenticated') {
    return <Navigate to="/login" replace />
  }

  return children
}
