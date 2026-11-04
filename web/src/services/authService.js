import apiClient from './apiClient'

// POST /api/auth/register, POST /api/auth/login -> { token, tokenType, expiresAt, user }
// GET  /api/users/me -> UserResponse

export async function login({ email, password }) {
  const { data } = await apiClient.post('/auth/login', { email, password })
  return data
}

/** role: 'CUSTOMER' veya 'PROVIDER' (ADMIN backend'de reddedilir). Usta için city zorunlu. */
export async function register({ firstName, lastName, email, phone, password, role, city, district }) {
  const { data } = await apiClient.post('/auth/register', {
    firstName,
    lastName,
    email,
    phone: phone || null,
    password,
    role,
    city: city || null,
    district: district || null,
  })
  return data
}

export async function fetchMe() {
  const { data } = await apiClient.get('/users/me')
  return data
}
