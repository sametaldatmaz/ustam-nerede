import axios from 'axios'
import { toApiError } from '../utils/apiError'
import { readSession } from './tokenStorage'

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
    Accept: 'application/json',
    'X-Requested-With': 'XMLHttpRequest',
  },
})

apiClient.interceptors.request.use((config) => {
  const session = readSession()
  if (session?.token) {
    config.headers.Authorization = `Bearer ${session.token}`
  }
  return config
})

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
