import { useFocusEffect } from '@react-navigation/native'
import { useCallback, useEffect, useState } from 'react'
import { AppState, Linking, Text, View } from 'react-native'
import { api } from '../api'
import { Alan, Dugme, Mesaj, Sayfa, Secim, stil } from '../parcalar'
import { DURUMLAR, ODEMELER, onayIste, para, tarih, useIslem } from '../yardimci'

const YESIL = '#15803d'
const KIRMIZI = '#b91c1c'
const GRI = '#4b5563'

export default function RandevularimEkrani({ route }) {
  const { hata, bekliyor, calistir } = useIslem()
  const [randevular, setRandevular] = useState(null)
  const [mesaj, setMesaj] = useState('')

  async function listele() {
    const sonuc = await api('GET', '/bookings/my?size=50')
    setRandevular(sonuc.content)
  }

  useFocusEffect(useCallback(() => { calistir(listele) }, []))

  useEffect(() => {
    const dinleyici = AppState.addEventListener('change', durum => {
      if (durum === 'active') calistir(listele)
    })
    return () => dinleyici.remove()
  }, [])

  useEffect(() => setMesaj(route.params?.mesaj || ''), [route.params])

  function islemYap(yontem, yol, veri, yazi) {
    setMesaj('')
    calistir(async () => {
      await api(yontem, yol, veri)
      await listele()
      setMesaj(yazi)
    })
  }

  function odemeAc(id, tur) {
    setMesaj('')
    calistir(async () => {
      const odeme = await api('POST', '/payments/bookings/' + id + '/' + tur)
      await Linking.openURL(odeme.paymentPageUrl)
    })
  }

  function onayla(id) {
    setMesaj('')
    calistir(async () => {
      const r = await api('POST', '/payments/bookings/' + id + '/approve')
      await listele()
      if (r.payment.status === 'CHARGE_FAILED') throw new Error('Kayıtlı karttan çekilemedi. Kalan tutarı kartla öde.')
      setMesaj('Ödeme tamamlandı.')
    })
  }

  function iptalEt(id) {
    onayIste('Randevuyu iptal et', 'Randevu iptal edilsin mi?', () =>
      islemYap('PUT', '/bookings/' + id + '/cancel', { reason: null }, 'Randevu iptal edildi.'))
  }

  function itirazEt(id, sebep) {
    islemYap('POST', '/payments/bookings/' + id + '/dispute', { reason: sebep }, 'İtirazın yöneticiye iletildi.')
  }

  function yorumYap(id, puan, yorum) {
    islemYap('POST', '/reviews', { bookingId: id, rating: puan, comment: yorum.trim() || null }, 'Yorumun için teşekkürler.')
  }

  return (
    <Sayfa yenile={() => calistir(listele)} bekliyor={bekliyor}>
      <Mesaj yazi={mesaj} />
      <Mesaj yazi={hata} hata />
      {randevular?.length === 0 && <Text style={stil.yazi}>Henüz randevun yok. Ustalar bölümünden bir usta seç.</Text>}
      {randevular?.map(r => (
        <RandevuKutusu key={r.id} r={r} bekliyor={bekliyor} {...{ odemeAc, onayla, iptalEt, itirazEt, yorumYap }} />
      ))}
    </Sayfa>
  )
}

function RandevuKutusu({ r, bekliyor, odemeAc, onayla, iptalEt, itirazEt, yorumYap }) {
  const [acik, setAcik] = useState('')
  const [yazi, setYazi] = useState('')
  const [puan, setPuan] = useState(5)
  const o = r.payment
  const aktif = r.status === 'PENDING' || r.status === 'CONFIRMED'

  return (
    <View style={stil.kutu}>
      <Text style={stil.altBaslik}>#{r.id} {r.provider.fullName}</Text>
      <Text style={stil.etiket}>{DURUMLAR[r.status]}</Text>
      <Text style={stil.yazi}>{r.category.name} · {tarih(r.scheduledAt)}</Text>
      <Text style={stil.yazi}>{r.description}</Text>
      <Text style={stil.soluk}>{r.address.addressLine} {r.address.district} / {r.address.city}</Text>

      {ODEMELER[o?.status] && (
        <Text style={stil.yazi}>
          Ödeme: {ODEMELER[o.status]} · Kapora {para(o.depositAmount)}{o.totalAmount ? ` · Toplam ${para(o.totalAmount)}` : ''}
        </Text>
      )}
      {o?.items?.map((k, i) => <Text key={i} style={stil.soluk}>{k.description}: {para(k.amount)}</Text>)}
      {o?.note && <Text style={stil.soluk}>{o.note}</Text>}

      {o?.status === 'DEPOSIT_PENDING' && aktif && (
        <Dugme yazi="Kaporayı öde" renk={YESIL} bekliyor={bekliyor} onPress={() => odemeAc(r.id, 'deposit')} />
      )}
      {o?.status === 'CHARGE_FAILED' && (
        <Dugme yazi={`Kalan tutarı öde (${para(o.remainingAmount)})`} renk={YESIL} bekliyor={bekliyor} onPress={() => odemeAc(r.id, 'remaining')} />
      )}
      {o?.status === 'AWAITING_APPROVAL' && (
        <>
          <Dugme yazi={`Onayla ve öde (${para(o.remainingAmount)})`} renk={YESIL} bekliyor={bekliyor} onPress={() => onayla(r.id)} />
          <Dugme yazi="İtiraz et" renk={GRI} onPress={() => setAcik(acik ? '' : 'itiraz')} />
        </>
      )}
      {acik === 'itiraz' && o?.status === 'AWAITING_APPROVAL' && (
        <>
          <Alan baslik="İtiraz sebebi" value={yazi} onChangeText={setYazi} maxLength={500} multiline />
          <Dugme yazi="İtirazı gönder" renk={KIRMIZI} bekliyor={bekliyor} onPress={() => itirazEt(r.id, yazi)} />
        </>
      )}
      {aktif && new Date(r.scheduledAt) > new Date() && (
        <Dugme yazi="Randevuyu iptal et" renk={GRI} bekliyor={bekliyor} onPress={() => iptalEt(r.id)} />
      )}
      {r.status === 'COMPLETED' && !r.reviewed && (
        <Dugme yazi="Ustayı değerlendir" onPress={() => setAcik(acik ? '' : 'yorum')} />
      )}
      {acik === 'yorum' && !r.reviewed && (
        <>
          <Secim secenekler={[5, 4, 3, 2, 1].map(p => ({ deger: p, yazi: '★ ' + p }))} secili={puan} sec={setPuan} />
          <Alan baslik="Yorumun" value={yazi} onChangeText={setYazi} maxLength={1000} multiline />
          <Dugme yazi="Yorumu gönder" renk={YESIL} bekliyor={bekliyor} onPress={() => yorumYap(r.id, puan, yazi)} />
        </>
      )}
    </View>
  )
}
