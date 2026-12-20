import apiClient from '../api/apiClient'

/**
 * POST /api/reviews (CUSTOMER) { bookingId, rating: 1-5, comment }
 * Backend yalnızca COMPLETED randevuyu ve bir kez değerlendirmeye izin verir.
 */
export async function createReview({ bookingId, rating, comment }) {
  const { data } = await apiClient.post('/reviews', { bookingId, rating, comment: comment?.trim() || null })
  return data
}
