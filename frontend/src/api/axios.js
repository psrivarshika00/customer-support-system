import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  withCredentials: true,
  headers: { 'Content-Type': 'application/json' },
})

let onUnauthorized = null

// Lets AuthContext react to a session expiring mid-app instead of every
// component checking status codes itself.
export function setOnUnauthorized(handler) {
  onUnauthorized = handler
}

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (!error.response) {
      error.message = 'Network error. Please check your connection.'
      return Promise.reject(error)
    }

    const { status } = error.response

    if (status === 401 && !error.config?.skipAuthHandler) {
      onUnauthorized?.()
    }

    if (status >= 500) {
      error.message = 'Something went wrong on our end. Please try again later.'
    }

    return Promise.reject(error)
  }
)

export default api
