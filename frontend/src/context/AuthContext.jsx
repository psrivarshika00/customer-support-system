import { createContext, useContext, useEffect, useState } from 'react'
import * as authApi from '../api/auth'
import { setOnUnauthorized } from '../api/axios'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [status, setStatus] = useState('loading')
  const [username, setUsername] = useState(null)

  useEffect(() => {
    setOnUnauthorized(() => {
      setUsername(null)
      setStatus('unauthenticated')
    })
  }, [])

  useEffect(() => {
    authApi.me().then((result) => {
      if (result) {
        setUsername(result.username)
        setStatus('authenticated')
      } else {
        setStatus('unauthenticated')
      }
    })
  }, [])

  async function login(usernameInput, password) {
    const result = await authApi.login(usernameInput, password)
    setUsername(result.username)
    setStatus('authenticated')
  }

  async function logout() {
    await authApi.logout()
    setUsername(null)
    setStatus('unauthenticated')
  }

  return (
    <AuthContext.Provider value={{ status, username, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  return useContext(AuthContext)
}
