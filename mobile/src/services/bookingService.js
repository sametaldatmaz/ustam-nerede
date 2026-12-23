import apiClient from '../api/apiClient'

export async function createBooking(booking) {
  const { data } = await apiClient.post('/bookings', booking)
  return data
}

export async function fetchMyBookings({ page = 0, size = 20 } = {}) {
  const { data } = await apiClient.get('/bookings/my', { params: { page, size } })
  return data
}

export async function fetchBooking(id) {
  const { data } = await apiClient.get(`/bookings/${id}`)
  return data
}

export async function cancelBooking(id, reason) {
  const { data } = await apiClient.put(`/bookings/${id}/cancel`, { reason: reason || null })
  return data
}
