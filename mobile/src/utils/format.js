// Tarih ve randevu durumu biçimlendirme. Durumlar backend BookingStatus enum'u ile birebir aynıdır.

export const BOOKING_STATUS = {
  PENDING: { label: 'Onay bekliyor', fg: '#b7791f', bg: '#fff6e0', icon: 'time-outline' },
  CONFIRMED: { label: 'Onaylandı', fg: '#17406f', bg: '#e3ebf6', icon: 'checkmark-circle-outline' },
  COMPLETED: { label: 'Tamamlandı', fg: '#0f9d58', bg: '#e5f6ed', icon: 'ribbon-outline' },
  REJECTED: { label: 'Reddedildi', fg: '#dc3545', bg: '#fdecee', icon: 'close-circle-outline' },
  CANCELLED: { label: 'İptal edildi', fg: '#5b6b82', bg: '#eef2f7', icon: 'ban-outline' },
}

// Ödeme durumları backend PaymentStatus enum'u ile aynıdır.
export const PAYMENT_STATUS = {
  DEPOSIT_PENDING: { label: 'Kapora bekleniyor', color: '#b7791f', bg: '#fff6e0' },
  DEPOSIT_PAID: { label: 'Kapora ödendi', color: '#17406f', bg: '#e3ebf6' },
  AWAITING_APPROVAL: { label: 'Onayınız bekleniyor', color: '#b7791f', bg: '#fff6e0' },
  DISPUTED: { label: 'İtiraz edildi', color: '#dc3545', bg: '#fdecee' },
  PAID: { label: 'Ödendi', color: '#0f9d58', bg: '#e5f6ed' },
  CHARGE_FAILED: { label: 'Ödeme alınamadı', color: '#dc3545', bg: '#fdecee' },
  REFUNDED: { label: 'Kapora iade edildi', color: '#5b6b82', bg: '#eef2f7' },
}

/** 1250.5 -> "1.250,50 TL" (Hermes'te Intl para birimi desteği sınırlı olduğundan elle biçimlenir). */
export function formatMoney(value) {
  if (value == null) return ''
  const [whole, cents] = Number(value).toFixed(2).split('.')
  return `${whole.replace(/\B(?=(\d{3})+(?!\d))/g, '.')},${cents} TL`
}

export const ROLE_LABELS = { CUSTOMER: 'Müşteri', PROVIDER: 'Usta', ADMIN: 'Yönetici' }

const MONTHS = ['Ocak', 'Şubat', 'Mart', 'Nisan', 'Mayıs', 'Haziran', 'Temmuz', 'Ağustos', 'Eylül', 'Ekim', 'Kasım', 'Aralık']
const MONTHS_SHORT = ['Oca', 'Şub', 'Mar', 'Nis', 'May', 'Haz', 'Tem', 'Ağu', 'Eyl', 'Eki', 'Kas', 'Ara']
const DAYS_SHORT = ['Paz', 'Pzt', 'Sal', 'Çar', 'Per', 'Cum', 'Cmt']

const pad = (n) => String(n).padStart(2, '0')

/**
 * Backend LocalDateTime değerini ("2026-11-20T10:00:00") saat dilimi kaydırmadan yerel tarih olarak okur.
 * Instant değerleri ("...Z") olduğu gibi Date'e çevrilir.
 */
export function parseDate(value) {
  if (!value) return null
  if (value instanceof Date) return value
  const m = /^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})(?::(\d{2}))?/.exec(value)
  if (m && !/([zZ]|[+-]\d{2}:?\d{2})$/.test(value)) {
    return new Date(+m[1], +m[2] - 1, +m[3], +m[4], +m[5], +(m[6] ?? 0))
  }
  const d = new Date(value)
  return Number.isNaN(d.getTime()) ? null : d
}

export function formatDate(value) {
  const d = parseDate(value)
  return d ? `${d.getDate()} ${MONTHS[d.getMonth()]} ${d.getFullYear()}` : ''
}

export function formatTime(value) {
  const d = parseDate(value)
  return d ? `${pad(d.getHours())}:${pad(d.getMinutes())}` : ''
}

export function dayChip(date) {
  return { day: DAYS_SHORT[date.getDay()], date: date.getDate(), month: MONTHS_SHORT[date.getMonth()] }
}

export function longDay(date) {
  return `${date.getDate()} ${MONTHS[date.getMonth()]} ${date.getFullYear()}`
}

/** Backend'in beklediği LocalDateTime biçimi: 2026-11-20T10:00:00 (saat dilimi eklenmez). */
export function toLocalDateTime(date, hour, minute = 0) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(hour)}:${pad(minute)}:00`
}

export function isFuture(value) {
  const d = parseDate(value)
  return Boolean(d) && d.getTime() > Date.now()
}
