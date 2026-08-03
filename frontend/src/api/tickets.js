import api from './axios'

export async function list({ status, category, page, size } = {}) {
  const params = {}
  if (status) params.status = status
  if (category) params.category = category
  if (page !== undefined) params.page = page
  if (size !== undefined) params.size = size

  const { data } = await api.get('/tickets', { params })
  return data
}

export async function get(id) {
  const { data } = await api.get(`/tickets/${id}`)
  return data
}

export async function getStats() {
  const { data } = await api.get('/tickets/stats')
  return data
}

export async function create(payload) {
  const { data } = await api.post('/tickets', payload)
  return data
}

export async function updateStatus(id, status) {
  const { data } = await api.patch(`/tickets/${id}/status`, { status })
  return data
}

export async function updateCategory(id, category) {
  const { data } = await api.patch(`/tickets/${id}/category`, { category })
  return data
}

export async function reply(id, body) {
  const { data } = await api.post(`/tickets/${id}/messages`, { body })
  return data
}
