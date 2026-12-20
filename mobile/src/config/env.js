import Constants from 'expo-constants'

// Backend adresi TEK YERDEN belirlenir.
// 1) mobile/.env içinde EXPO_PUBLIC_API_URL verilmişse o kullanılır (ör. http://192.168.1.20:8081).
// 2) Verilmemişse Expo geliştirme sunucusunun çalıştığı bilgisayarın IP'si alınır ve
//    backend portu (8081) eklenir. Telefon QR kodla bu bilgisayara bağlandığı için
//    aynı IP'de çalışan backend'e de ulaşabilir.
// Not: Telefondaki "localhost" telefonun kendisidir; bu yüzden localhost kullanılmaz.
export const BACKEND_PORT = 8081

function detectDevServerHost() {
  const hostUri =
    Constants.expoConfig?.hostUri ??
    Constants.expoGoConfig?.debuggerHost ??
    Constants.manifest2?.extra?.expoGo?.debuggerHost ??
    ''
  const host = hostUri.split(':')[0]
  // Tünel (exp.direct) adresleri backend'e ulaşmaz; bu durumda .env gerekir.
  if (!host || host.endsWith('.exp.direct') || host.endsWith('.ngrok.io')) return null
  return host
}

function resolveBaseUrl() {
  const fromEnv = process.env.EXPO_PUBLIC_API_URL?.trim()
  if (fromEnv) return fromEnv.replace(/\/+$/, '')
  const host = detectDevServerHost()
  return host ? `http://${host}:${BACKEND_PORT}` : `http://localhost:${BACKEND_PORT}`
}

/** Örn. http://192.168.1.20:8081 */
export const BACKEND_URL = resolveBaseUrl()
/** Tüm API istekleri bu adrese gider: http://192.168.1.20:8081/api */
export const API_BASE_URL = `${BACKEND_URL}/api`

/** Backend'in yayınladığı herkese açık sayfalar (Google Play'de de bu adresler verilir). */
export const PRIVACY_URL = `${BACKEND_URL}/gizlilik.html`
export const ACCOUNT_DELETION_URL = `${BACKEND_URL}/hesap-silme.html`
