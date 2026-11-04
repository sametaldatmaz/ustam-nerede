import axios from 'axios'
import { toApiError } from '../utils/apiError'
import { readSession } from './tokenStorage'

// Tüm backend istekleri bu tek Axios örneği üzerinden yapılır.
// Endpoint'e özel servisler (authService, providerService, bookingService, ...) bunu kullanır.
const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
    Accept: 'application/json',
    // Spring Security bu başlığı görünce "WWW-Authenticate: Basic" göndermez;
    // böylece tarayıcı kendi kullanıcı adı/şifre penceresini açmaz.
    'X-Requested-With': 'XMLHttpRequest',
  },
})

// Oturum varsa her isteğe JWT eklenir.
apiClient.interceptors.request.use((config) => {
  const session = readSession()
  if (session?.token) {
    config.headers.Authorization = `Bearer ${session.token}`
  }
  return config
})

// Oturum geçersizleşirse (süre doldu, hesap kapatıldı) AuthContext'e haber verilir.
const unauthorizedListeners = new Set()
export const onUnauthorized = (listener) => {
  unauthorizedListeners.add(listener)
  return () => unauthorizedListeners.delete(listener)
}

apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    const apiError = toApiError(error)
    const sentToken = Boolean(error?.config?.headers?.Authorization)
    if (sentToken && apiError.status === 401) {
      unauthorizedListeners.forEach((listener) => listener(apiError))
    }
    return Promise.reject(apiError)
  },
)

export default apiClient
