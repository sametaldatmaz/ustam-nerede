import apiClient from './apiClient'

let configPromise = null

export function fetchPaymentConfig() {
  if (!configPromise) {
    configPromise = apiClient
      .get('/payments/config')
      .then(({ data }) => data)
      .catch((error) => {
        configPromise = null
        throw error
      })
  }
  return configPromise
}

export async function startCheckout(bookingId, type) {
  const { data } = await apiClient.post(`/payments/bookings/${bookingId}/${type}`)
  return data
}

export async function approvePrice(bookingId) {
  const { data } = await apiClient.post(`/payments/bookings/${bookingId}/approve`)
  return data
}

export async function disputePrice(bookingId, reason) {
  const { data } = await apiClient.post(`/payments/bookings/${bookingId}/dispute`, { reason })
  return data
}

export async function fetchPaymentIssues({ page = 0, size = 50 } = {}) {
  const { data } = await apiClient.get('/admin/payments/issues', { params: { page, size } })
  return data
}

export async function resolvePayment(bookingId, items) {
  const { data } = await apiClient.post(`/admin/payments/bookings/${bookingId}/resolve`, { items: items ?? null })
  return data
}
