import apiClient from './apiClient'

// /api/admin/** uçları yalnızca ADMIN rolüyle çalışır (backend'de denetlenir).

export async function fetchStats() {
  const { data } = await apiClient.get('/admin/stats')
  return data
}

export async function fetchUsers({ role, page = 0, size = 20 } = {}) {
  const { data } = await apiClient.get('/admin/users', { params: { role: role || undefined, page, size } })
  return data
}

export async function setUserEnabled(id, enabled) {
  const { data } = await apiClient.put(`/admin/users/${id}/enabled`, { value: enabled })
  return data
}

export async function fetchAdminProviders({ approved, page = 0, size = 20 } = {}) {
  const { data } = await apiClient.get('/admin/providers', { params: { approved: approved ?? undefined, page, size } })
  return data
}

export async function setProviderApproved(id, approved) {
  const { data } = await apiClient.put(`/admin/providers/${id}/approval`, { value: approved })
  return data
}

export async function fetchAdminBookings({ status, page = 0, size = 20 } = {}) {
  const { data } = await apiClient.get('/admin/bookings', { params: { status: status || undefined, page, size } })
  return data
}

export async function fetchAllCategories() {
  const { data } = await apiClient.get('/admin/categories')
  return data
}
