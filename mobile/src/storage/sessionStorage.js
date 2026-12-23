import AsyncStorage from '@react-native-async-storage/async-storage'
import * as ExpoSecureStore from 'expo-secure-store'
import { Platform } from 'react-native'

const SecureStore =
  Platform.OS === 'web'
    ? {
        getItemAsync: (k) => AsyncStorage.getItem(k),
        setItemAsync: (k, v) => AsyncStorage.setItem(k, v),
        deleteItemAsync: (k) => AsyncStorage.removeItem(k),
      }
    : ExpoSecureStore

const TOKEN_KEY = 'ustamnerede.token'
const SESSION_KEY = 'ustamnerede.session'

let cachedToken = null

export function getToken() {
  return cachedToken
}

export async function loadSession() {
  try {
    const [token, raw] = await Promise.all([SecureStore.getItemAsync(TOKEN_KEY), AsyncStorage.getItem(SESSION_KEY)])
    if (!token || !raw) return null
    const meta = JSON.parse(raw)
    cachedToken = token
    return { token, expiresAt: meta.expiresAt, user: meta.user }
  } catch {
    return null
  }
}

export async function saveSession({ token, expiresAt, user }) {
  cachedToken = token
  await Promise.all([
    SecureStore.setItemAsync(TOKEN_KEY, token),
    AsyncStorage.setItem(SESSION_KEY, JSON.stringify({ expiresAt, user })),
  ])
}

export async function updateStoredUser(user) {
  try {
    const raw = await AsyncStorage.getItem(SESSION_KEY)
    const meta = raw ? JSON.parse(raw) : {}
    await AsyncStorage.setItem(SESSION_KEY, JSON.stringify({ ...meta, user }))
  } catch {
  }
}

export async function clearSession() {
  cachedToken = null
  await Promise.allSettled([SecureStore.deleteItemAsync(TOKEN_KEY), AsyncStorage.removeItem(SESSION_KEY)])
}

export function isExpired(session) {
  return !session?.expiresAt || new Date(session.expiresAt).getTime() <= Date.now()
}
