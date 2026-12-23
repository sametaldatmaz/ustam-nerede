import apiClient from '../api/apiClient'

export async function login({ email, password }) {
  const { data } = await apiClient.post('/auth/login', { email: email.trim(), password })
  return data
}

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

export async function deleteAccount(password) {
  await apiClient.delete('/users/me', { data: { password } })
}

export async function fetchMe() {
  const { data } = await apiClient.get('/users/me')
  return data
}
