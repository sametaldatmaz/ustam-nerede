// Form doğrulama kuralları. Uzunluk sınırları veritabanı şemasıyla aynıdır
// (users: first_name/last_name 50, email 120, phone 20; bookings.description 1000).

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/
const PHONE_PATTERN = /^(\+90|0)?5\d{9}$/

export function validateEmail(value) {
  const email = value.trim()
  if (!email) return 'E-posta adresi gerekli.'
  if (email.length > 120) return 'E-posta en fazla 120 karakter olabilir.'
  if (!EMAIL_PATTERN.test(email)) return 'Geçerli bir e-posta adresi girin.'
  return null
}

export function validateName(value, label) {
  const name = value.trim()
  if (!name) return `${label} gerekli.`
  if (name.length < 2) return `${label} en az 2 karakter olmalı.`
  if (name.length > 50) return `${label} en fazla 50 karakter olabilir.`
  return null
}

export function validatePhone(value) {
  const phone = value.replace(/[\s()-]/g, '')
  if (!phone) return null
  if (!PHONE_PATTERN.test(phone)) return 'Telefonu 05XX XXX XX XX biçiminde girin.'
  return null
}

export function validatePassword(value) {
  if (!value) return 'Şifre gerekli.'
  if (value.length < 8) return 'Şifre en az 8 karakter olmalı.'
  if (!/[A-Za-zÇĞİÖŞÜçğıöşü]/.test(value) || !/\d/.test(value)) return 'Şifre en az bir harf ve bir rakam içermeli.'
  return null
}

/** Hata içeren alanları döner; boş nesne = form geçerli. */
export function collectErrors(rules) {
  return Object.fromEntries(Object.entries(rules).filter(([, message]) => Boolean(message)))
}
