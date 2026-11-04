// Oturum token'ı tarayıcıda saklanır; sayfa yenilendiğinde oturum korunur.
// Erişim engellenmiş depolamada (gizli pencere vb.) sessizce bellekte çalışır.
const KEY = 'ustam-nerede.session'
let memory = null

export function readSession() {
  try {
    const raw = window.localStorage.getItem(KEY)
    return raw ? JSON.parse(raw) : memory
  } catch {
    return memory
  }
}

export function writeSession(session) {
  memory = session
  try {
    window.localStorage.setItem(KEY, JSON.stringify(session))
  } catch {
    // Depolama yoksa yalnızca bellekte tutulur.
  }
}

export function clearSession() {
  memory = null
  try {
    window.localStorage.removeItem(KEY)
  } catch {
    // yoksay
  }
}

export function isExpired(session) {
  return !session?.expiresAt || new Date(session.expiresAt).getTime() <= Date.now()
}
