// Tarih ve randevu durumu biçimlendirme. Durumlar backend BookingStatus enum'u ile birebir aynıdır.

export const BOOKING_STATUS = {
  PENDING: { label: 'Onay bekliyor', tone: 'warning' },
  CONFIRMED: { label: 'Onaylandı', tone: 'info' },
  COMPLETED: { label: 'Tamamlandı', tone: 'success' },
  REJECTED: { label: 'Reddedildi', tone: 'danger' },
  CANCELLED: { label: 'İptal edildi', tone: 'muted' },
}

// Ödeme durumları backend PaymentStatus enum'u ile aynıdır.
export const PAYMENT_STATUS = {
  NOT_REQUIRED: { label: 'Ödeme yok', tone: 'muted' },
  DEPOSIT_PENDING: { label: 'Kapora bekleniyor', tone: 'warning' },
  DEPOSIT_PAID: { label: 'Kapora ödendi', tone: 'info' },
  AWAITING_APPROVAL: { label: 'Ücret onayı bekleniyor', tone: 'warning' },
  DISPUTED: { label: 'İtiraz edildi', tone: 'danger' },
  PAID: { label: 'Ödendi', tone: 'success' },
  CHARGE_FAILED: { label: 'Ödeme alınamadı', tone: 'danger' },
  REFUNDED: { label: 'Kapora iade edildi', tone: 'muted' },
}

const MONEY = new Intl.NumberFormat('tr-TR', { style: 'currency', currency: 'TRY' })

/** 1250.5 -> "₺1.250,50" */
export function formatMoney(value) {
  return value == null ? '' : MONEY.format(Number(value))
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
