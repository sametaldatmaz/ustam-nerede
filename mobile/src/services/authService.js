import apiClient from '../api/apiClient'

// POST /api/auth/register, POST /api/auth/login -> { token, tokenType, expiresAt, user }
// GET  /api/users/me -> UserResponse

export async function login({ email, password }) {
  const { data } = await apiClient.post('/auth/login', { email: email.trim(), password })
  return data
}

/**
 * Mobil uygulamadan müşteri hesabı açılır (role: CUSTOMER).
 * Backend RegisterRequest alanları: firstName, lastName, email, phone, password, role, city, district.
 * "Şifre tekrar" yalnızca istemcide kontrol edilir, API'ye gönderilmez.
 */
export async function register({ firstName, lastName, email, phone, password }) {
  const { data } = await apiClient.post('/auth/register', {
    firstName: firstName.trim(),
    lastName: lastName.trim(),
    email: email.trim(),
    phone: phone.trim() || null,
    password,
    role: 'CUSTOMER',
  })
  return data
}

/**
 * DELETE /api/users/me { password } -> 204
 * Hesap silinir (kişisel veriler anonimleştirilir), aktif randevular iptal edilir.
 */
export async function deleteAccount(password) {
  await apiClient.delete('/users/me', { data: { password } })
}

export async function fetchMe() {
  const { data } = await apiClient.get('/users/me')
  return data
}
