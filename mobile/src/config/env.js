import Constants from 'expo-constants'

export const BACKEND_PORT = 8081

function detectDevServerHost() {
  const hostUri =
    Constants.expoConfig?.hostUri ??
    Constants.expoGoConfig?.debuggerHost ??
    Constants.manifest2?.extra?.expoGo?.debuggerHost ??
    ''
  const host = hostUri.split(':')[0]
  if (!host || host.endsWith('.exp.direct') || host.endsWith('.ngrok.io')) return null
  return host
}

function resolveBaseUrl() {
  const fromEnv = process.env.EXPO_PUBLIC_API_URL?.trim()
  if (fromEnv) return fromEnv.replace(/\/+$/, '')
  const host = detectDevServerHost()
  return host ? `http://${host}:${BACKEND_PORT}` : `http://localhost:${BACKEND_PORT}`
}

export const BACKEND_URL = resolveBaseUrl()
export const API_BASE_URL = `${BACKEND_URL}/api`

export const photoUri = (url) => (url?.startsWith('/') ? `${BACKEND_URL}${url}` : url)

export const PRIVACY_URL = `${BACKEND_URL}/gizlilik.html`
export const ACCOUNT_DELETION_URL = `${BACKEND_URL}/hesap-silme.html`
