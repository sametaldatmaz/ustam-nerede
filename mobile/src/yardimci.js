import { useState } from 'react'
import { Alert, Platform } from 'react-native'

export const DURUMLAR = {
  PENDING: 'Onay bekliyor',
  CONFIRMED: 'Onaylandı',
  COMPLETED: 'Tamamlandı',
  REJECTED: 'Reddedildi',
  CANCELLED: 'İptal edildi',
}

export const ODEMELER = {
  DEPOSIT_PENDING: 'Kapora bekleniyor',
  DEPOSIT_PAID: 'Kapora ödendi',
  AWAITING_APPROVAL: 'Ücret onayı bekleniyor',
  DISPUTED: 'İtiraz edildi',
  PAID: 'Ödendi',
  CHARGE_FAILED: 'Ödeme alınamadı',
  REFUNDED: 'Kapora iade edildi',
}

export const AYLAR = ['Oca', 'Şub', 'Mar', 'Nis', 'May', 'Haz', 'Tem', 'Ağu', 'Eyl', 'Eki', 'Kas', 'Ara']

export function tarih(deger) {
  const [gun, saat] = deger.split('T')
  const [yil, ay, gunNo] = gun.split('-')
  return `${Number(gunNo)} ${AYLAR[ay - 1]} ${yil} ${saat.slice(0, 5)}`
}

export function para(tutar) {
  return Number(tutar).toFixed(2).replace('.', ',') + ' TL'
}

export function onayIste(baslik, yazi, islem) {
  if (Platform.OS === 'web') {
    if (window.confirm(yazi)) islem()
    return
  }
  Alert.alert(baslik, yazi, [
    { text: 'Vazgeç', style: 'cancel' },
    { text: 'Evet', onPress: islem },
  ])
}

export function useIslem() {
  const [hata, setHata] = useState('')
  const [bekliyor, setBekliyor] = useState(false)

  async function calistir(islem) {
    setHata('')
    setBekliyor(true)
    try {
      await islem()
    } catch (e) {
      setHata(e.message)
    } finally {
      setBekliyor(false)
    }
  }

  return { hata, bekliyor, calistir }
}
