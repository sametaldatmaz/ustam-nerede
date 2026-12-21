import { Linking } from 'react-native'
import apiClient from '../api/apiClient'

// iyzico ödemeleri. Kart bilgisi uygulamaya hiç girilmez: ödeme, iyzico'nun güvenli sayfasında
// telefonun tarayıcısında yapılır. Ödeme bitince "Randevularım" ekranına dönülüp liste yenilenir.

let configPromise = null

// GET /api/payments/config -> { enabled, depositAmount, approvalHours }
export function fetchPaymentConfig() {
  if (!configPromise) {
    configPromise = apiClient
      .get('/payments/config')
      .then(({ data }) => data)
      .catch(() => {
        configPromise = null
        return { enabled: false }
      })
  }
  return configPromise
}

/** type: 'deposit' (kapora) | 'remaining' (kalan tutar). iyzico ödeme sayfasını tarayıcıda açar. */
export async function openCheckout(bookingId, type) {
  const { data } = await apiClient.post(`/payments/bookings/${bookingId}/${type}`)
  if (!data.paymentPageUrl) throw new Error('Ödeme sayfası açılamadı. Lütfen tekrar deneyin.')
  await Linking.openURL(data.paymentPageUrl)
  return data
}

// POST /api/payments/bookings/{id}/approve -> ücret onaylanır, kalan tutar kayıtlı karttan çekilir
export async function approvePrice(bookingId) {
  const { data } = await apiClient.post(`/payments/bookings/${bookingId}/approve`)
  return data
}

// POST /api/payments/bookings/{id}/dispute -> itiraz yöneticiye gider, otomatik çekim durur
export async function disputePrice(bookingId, reason) {
  const { data } = await apiClient.post(`/payments/bookings/${bookingId}/dispute`, { reason })
  return data
}
