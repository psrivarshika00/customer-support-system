import { describe, expect, it, vi, beforeEach } from 'vitest'
import { act, render, screen, waitFor } from '@testing-library/react'
import api from '../api/axios'
import { AuthProvider, useAuth } from './AuthContext'

vi.mock('../api/axios', () => ({
  default: {
    post: vi.fn(),
    get: vi.fn(),
  },
  setOnUnauthorized: vi.fn(),
}))

function Probe() {
  const { status, username, login, logout } = useAuth()
  return (
    <div>
      <span data-testid="status">{status}</span>
      <span data-testid="username">{username ?? ''}</span>
      <button onClick={() => login('admin', 'secret')}>login</button>
      <button onClick={() => logout()}>logout</button>
    </div>
  )
}

describe('AuthProvider', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('starts unauthenticated when there is no active session', async () => {
    api.get.mockRejectedValue(new Error('Unauthorized'))

    render(
      <AuthProvider>
        <Probe />
      </AuthProvider>
    )

    expect(screen.getByTestId('status')).toHaveTextContent('loading')
    await waitFor(() =>
      expect(screen.getByTestId('status')).toHaveTextContent('unauthenticated')
    )
  })

  it('becomes authenticated when a session already exists', async () => {
    api.get.mockResolvedValue({ data: { username: 'admin' } })

    render(
      <AuthProvider>
        <Probe />
      </AuthProvider>
    )

    await waitFor(() =>
      expect(screen.getByTestId('status')).toHaveTextContent('authenticated')
    )
    expect(screen.getByTestId('username')).toHaveTextContent('admin')
  })

  it('login updates status and username', async () => {
    api.get.mockRejectedValue(new Error('Unauthorized'))
    api.post.mockResolvedValue({ data: { username: 'admin' } })

    render(
      <AuthProvider>
        <Probe />
      </AuthProvider>
    )
    await waitFor(() =>
      expect(screen.getByTestId('status')).toHaveTextContent('unauthenticated')
    )

    await act(async () => {
      screen.getByText('login').click()
    })

    expect(screen.getByTestId('status')).toHaveTextContent('authenticated')
    expect(screen.getByTestId('username')).toHaveTextContent('admin')
  })

  it('logout clears status and username', async () => {
    api.get.mockResolvedValue({ data: { username: 'admin' } })
    api.post.mockResolvedValue({})

    render(
      <AuthProvider>
        <Probe />
      </AuthProvider>
    )
    await waitFor(() =>
      expect(screen.getByTestId('status')).toHaveTextContent('authenticated')
    )

    await act(async () => {
      screen.getByText('logout').click()
    })

    expect(screen.getByTestId('status')).toHaveTextContent('unauthenticated')
    expect(screen.getByTestId('username')).toHaveTextContent('')
  })
})
