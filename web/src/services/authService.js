import apiClient from './apiClient'

export async function login({ email, password }) {
  const { data } = await apiClient.post('/auth/login', { email, password })
  return data
}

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
