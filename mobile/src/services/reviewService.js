import apiClient from '../api/apiClient'

export async function createReview({ bookingId, rating, comment }) {
  const { data } = await apiClient.post('/reviews', { bookingId, rating, comment: comment?.trim() || null })
  return data
}
