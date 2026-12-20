// İstemci tarafı kontroller backend RegisterRequest/LoginRequest kurallarıyla aynıdır.
export const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const HAS_LETTER = /[A-Za-zÇĞİÖŞÜçğıöşü]/
const HAS_DIGIT = /\d/

export function validateLogin({ email, password }) {
  const errors = {}
  if (!email.trim()) errors.email = 'E-posta gerekli.'
  else if (!EMAIL_RE.test(email.trim())) errors.email = 'Geçerli bir e-posta adresi girin.'
  if (!password) errors.password = 'Şifre gerekli.'
  return errors
}

export function validateRegister(form) {
  const errors = {}
  const len = (v) => v.trim().length
  if (len(form.firstName) < 2 || len(form.firstName) > 50) errors.firstName = 'Ad 2-50 karakter olmalı.'
  if (len(form.lastName) < 2 || len(form.lastName) > 50) errors.lastName = 'Soyad 2-50 karakter olmalı.'
  if (!form.email.trim()) errors.email = 'E-posta gerekli.'
  else if (!EMAIL_RE.test(form.email.trim()) || len(form.email) > 120) errors.email = 'Geçerli bir e-posta adresi girin.'
  if (form.phone.trim() && !/^[0-9+()\s-]{10,20}$/.test(form.phone.trim())) errors.phone = 'Geçerli bir telefon numarası girin.'
  if (form.password.length < 8 || form.password.length > 72) errors.password = 'Şifre 8-72 karakter olmalı.'
  else if (!HAS_LETTER.test(form.password) || !HAS_DIGIT.test(form.password)) {
    errors.password = 'Şifre en az bir harf ve bir rakam içermeli.'
  }
  if (!form.passwordConfirm) errors.passwordConfirm = 'Şifrenizi tekrar girin.'
  else if (form.passwordConfirm !== form.password) errors.passwordConfirm = 'Şifreler eşleşmiyor.'
  return errors
}
