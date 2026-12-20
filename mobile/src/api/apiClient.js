import axios from 'axios'
import { API_BASE_URL } from '../config/env'
import { getToken } from '../storage/sessionStorage'
import { toApiError } from '../utils/apiError'

// Tüm backend istekleri bu tek Axios örneği üzerinden yapılır.
// Adres src/config/env.js'den gelir (tek yer).
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
    Accept: 'application/json',
  },
})

// Oturum varsa her isteğe JWT eklenir.
apiClient.interceptors.request.use((config) => {
  const token = getToken()
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// Oturum geçersizleşirse (süre doldu, hesap kapatıldı) AuthContext'e haber verilir.
const unauthorizedListeners = new Set()
export function onUnauthorized(listener) {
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
