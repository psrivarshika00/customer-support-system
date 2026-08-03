import api from './axios'

export async function login(username, password) {
  const { data } = await api.post(
    '/auth/login',
    { username, password },
    { skipAuthHandler: true }
  )
  return data
}

export async function logout() {
  await api.post('/auth/logout')
}

export async function me() {
  try {
    const { data } = await api.get('/auth/me', { skipAuthHandler: true })
    return data
  } catch {
    return null
  }
}
