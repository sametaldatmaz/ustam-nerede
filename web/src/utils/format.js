// Tarih ve randevu durumu biçimlendirme. Durumlar backend BookingStatus enum'u ile birebir aynıdır.

export const BOOKING_STATUS = {
  PENDING: { label: 'Onay bekliyor', tone: 'warning' },
  CONFIRMED: { label: 'Onaylandı', tone: 'info' },
  COMPLETED: { label: 'Tamamlandı', tone: 'success' },
  REJECTED: { label: 'Reddedildi', tone: 'danger' },
  CANCELLED: { label: 'İptal edildi', tone: 'muted' },
}

export const ROLE_LABELS = { CUSTOMER: 'Müşteri', PROVIDER: 'Usta', ADMIN: 'Yönetici' }

export function formatDate(value) {
  return value ? new Date(value).toLocaleDateString('tr-TR', { day: 'numeric', month: 'long', year: 'numeric' }) : ''
}

export function formatTime(value) {
  return value ? new Date(value).toLocaleTimeString('tr-TR', { hour: '2-digit', minute: '2-digit' }) : ''
}

export function formatDateTime(value) {
  return value ? `${formatDate(value)} ${formatTime(value)}` : ''
}

/** Randevu saati geçmediyse true (iptal butonunu göstermek için). */
export function isFuture(value) {
  return new Date(value).getTime() > Date.now()
}
