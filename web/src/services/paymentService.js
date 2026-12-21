import apiClient from './apiClient'

// iyzico ödemeleri. Kart bilgisi bu uygulamaya hiç gelmez: kart, iyzico'nun ödeme formuna girilir.
// GET  /api/payments/config                      -> { enabled, depositAmount, approvalHours }
// POST /api/payments/bookings/{id}/deposit       -> kapora için iyzico ödeme formu
// POST /api/payments/bookings/{id}/remaining     -> kalan tutar için iyzico ödeme formu
// POST /api/payments/bookings/{id}/approve       -> ücreti onayla, kayıtlı karttan çek
// POST /api/payments/bookings/{id}/dispute       -> ücrete itiraz

let configPromise = null

/** Ödeme ayarları uygulama boyunca değişmez; bir kez alınır. */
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

/** type: 'deposit' | 'remaining' */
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

// Yönetici
export async function fetchPaymentIssues({ page = 0, size = 50 } = {}) {
  const { data } = await apiClient.get('/admin/payments/issues', { params: { page, size } })
  return data
}

/** items boşsa ustanın ücreti aynen onaylanır; doluysa ücret bu kalemlerle düzeltilir. */
export async function resolvePayment(bookingId, items) {
  const { data } = await apiClient.post(`/admin/payments/bookings/${bookingId}/resolve`, { items: items ?? null })
  return data
}
