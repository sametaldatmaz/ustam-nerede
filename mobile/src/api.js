import * as SecureStore from 'expo-secure-store'
import { Platform } from 'react-native'

export const ADRES = process.env.EXPO_PUBLIC_API_URL || 'https://dsc1qfu3sjdl4.cloudfront.net'
const ANAHTAR = 'ustamnerede.oturum'

let token = null
let oturumBitince = () => {}

export async function api(yontem, yol, veri) {
  const basliklar = { 'Content-Type': 'application/json' }
  if (token) basliklar.Authorization = 'Bearer ' + token

  let yanit
  try {
    yanit = await fetch(ADRES + '/api' + yol, {
      method: yontem,
      headers: basliklar,
      body: veri ? JSON.stringify(veri) : undefined,
    })
  } catch {
    throw new Error('Sunucuya ulaşılamadı. İnternet bağlantını kontrol et.')
  }
  const sonuc = await yanit.json().catch(() => null)

  if (yanit.status === 401 && token) oturumBitince()
  if (!yanit.ok) {
    const alanlar = Object.values(sonuc?.fieldErrors || {})
    throw new Error(alanlar.join(' ') || sonuc?.message || 'Bir hata oluştu.')
  }
  return sonuc
}

export function oturumBitinceCalistir(islem) {
  oturumBitince = islem
}

export async function oturumKaydet(sonuc) {
  token = sonuc.token
  const kayit = JSON.stringify(sonuc)
  if (Platform.OS === 'web') localStorage.setItem(ANAHTAR, kayit)
  else await SecureStore.setItemAsync(ANAHTAR, kayit)
}

export async function oturumOku() {
  try {
    const kayit = Platform.OS === 'web' ? localStorage.getItem(ANAHTAR) : await SecureStore.getItemAsync(ANAHTAR)
    const sonuc = JSON.parse(kayit)
    if (!sonuc || new Date(sonuc.expiresAt) < new Date()) return null
    token = sonuc.token
    return sonuc.user
  } catch {
    return null
  }
}

export async function oturumSil() {
  token = null
  if (Platform.OS === 'web') localStorage.removeItem(ANAHTAR)
  else await SecureStore.deleteItemAsync(ANAHTAR)
}
