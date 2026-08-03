import { describe, expect, it, vi, beforeEach } from 'vitest'
import api from './axios'
import { login, logout, me } from './auth'

vi.mock('./axios', () => ({
  default: {
    post: vi.fn(),
    get: vi.fn(),
  },
}))

describe('auth api', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('login posts credentials and returns response data', async () => {
    api.post.mockResolvedValue({ data: { username: 'admin' } })

    const result = await login('admin', 'secret')

    expect(api.post).toHaveBeenCalledWith(
      '/auth/login',
      { username: 'admin', password: 'secret' },
      { skipAuthHandler: true }
    )
    expect(result).toEqual({ username: 'admin' })
  })

  it('login propagates errors from the api', async () => {
    api.post.mockRejectedValue(new Error('Unauthorized'))

    await expect(login('admin', 'wrong')).rejects.toThrow('Unauthorized')
  })

  it('logout posts to the logout endpoint', async () => {
    api.post.mockResolvedValue({})

    await logout()

    expect(api.post).toHaveBeenCalledWith('/auth/logout')
  })

  it('me returns the current user when authenticated', async () => {
    api.get.mockResolvedValue({ data: { username: 'admin' } })

    const result = await me()

    expect(api.get).toHaveBeenCalledWith('/auth/me', { skipAuthHandler: true })
    expect(result).toEqual({ username: 'admin' })
  })

  it('me returns null when the request fails', async () => {
    api.get.mockRejectedValue(new Error('Unauthorized'))

    const result = await me()

    expect(result).toBeNull()
  })
})
