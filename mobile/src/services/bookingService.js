import apiClient from '../api/apiClient'

// Müşteri bilgisi gönderilmez; backend oturumdaki JWT'den alır.

/**
 * POST /api/bookings (CUSTOMER)
 * { providerId, categoryId, scheduledAt: "2026-11-20T10:00:00", city, district, addressLine, description }
 */
export async function createBooking(booking) {
  const { data } = await apiClient.post('/bookings', booking)
  return data
}

// GET /api/bookings/my (CUSTOMER) -> PageResponse<BookingResponse>
export async function fetchMyBookings({ page = 0, size = 20 } = {}) {
  const { data } = await apiClient.get('/bookings/my', { params: { page, size } })
  return data
}

// GET /api/bookings/{id}
export async function fetchBooking(id) {
  const { data } = await apiClient.get(`/bookings/${id}`)
  return data
}

// PUT /api/bookings/{id}/cancel (CUSTOMER) - yalnızca PENDING/CONFIRMED ve saati gelmemiş randevular
export async function cancelBooking(id, reason) {
  const { data } = await apiClient.put(`/bookings/${id}/cancel`, { reason: reason || null })
  return data
}
