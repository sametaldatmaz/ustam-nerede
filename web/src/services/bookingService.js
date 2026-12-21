import apiClient from './apiClient'

// POST /api/bookings (CUSTOMER), GET /api/bookings/my (CUSTOMER), GET /api/bookings/provider (PROVIDER)
// GET /api/bookings/{id}, PUT /api/bookings/{id}/status (PROVIDER), PUT /api/bookings/{id}/cancel (CUSTOMER)
// Müşteri bilgisi gönderilmez; backend oturumdan alır.

export async function createBooking(booking) {
  const { data } = await apiClient.post('/bookings', booking)
  return data
}

export async function fetchMyBookings({ page = 0, size = 20 } = {}) {
  const { data } = await apiClient.get('/bookings/my', { params: { page, size } })
  return data
}

export async function fetchProviderBookings({ status, page = 0, size = 20 } = {}) {
  const { data } = await apiClient.get('/bookings/provider', { params: { status: status || undefined, page, size } })
  return data
}

/** status: 'CONFIRMED' | 'REJECTED' | 'COMPLETED' */
export async function updateBookingStatus(id, status, reason) {
  const { data } = await apiClient.put(`/bookings/${id}/status`, { status, reason: reason || null })
  return data
}

export async function cancelBooking(id, reason) {
  const { data } = await apiClient.put(`/bookings/${id}/cancel`, { reason: reason || null })
  return data
}

export async function createReview({ bookingId, rating, comment }) {
  const { data } = await apiClient.post('/reviews', { bookingId, rating, comment: comment || null })
  return data
}

export async function fetchBooking(id) {
  const { data } = await apiClient.get(`/bookings/${id}`)
  return data
}

/** Usta işi tamamlarken ücret kalemlerini gönderir (ödeme açıksa zorunlu). */
export async function completeBooking(id, items) {
  const { data } = await apiClient.put(`/bookings/${id}/status`, { status: 'COMPLETED', items: items ?? null })
  return data
}
