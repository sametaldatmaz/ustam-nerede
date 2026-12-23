import { Linking } from 'react-native'
import apiClient from '../api/apiClient'

let configPromise = null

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

export async function openCheckout(bookingId, type) {
  const { data } = await apiClient.post(`/payments/bookings/${bookingId}/${type}`)
  if (!data.paymentPageUrl) throw new Error('Ödeme sayfası açılamadı. Lütfen tekrar deneyin.')
  await Linking.openURL(data.paymentPageUrl)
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
