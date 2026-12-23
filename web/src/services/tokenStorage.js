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
  }
}

export function clearSession() {
  memory = null
  try {
    window.localStorage.removeItem(KEY)
  } catch {
  }
}

export function isExpired(session) {
  return !session?.expiresAt || new Date(session.expiresAt).getTime() <= Date.now()
}
