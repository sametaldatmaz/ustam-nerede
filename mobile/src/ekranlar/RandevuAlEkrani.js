import { useEffect, useState } from 'react'
import { Switch, Text, View } from 'react-native'
import { api } from '../api'
import { Alan, Dugme, Mesaj, Sayfa, Secim, stil } from '../parcalar'
import { AYLAR, para, useIslem } from '../yardimci'

const ikiHane = sayi => String(sayi).padStart(2, '0')

function gunleriHazirla() {
  const gunler = []
  for (let i = 1; i <= 30; i++) {
    const g = new Date()
    g.setDate(g.getDate() + i)
    gunler.push({
      deger: `${g.getFullYear()}-${ikiHane(g.getMonth() + 1)}-${ikiHane(g.getDate())}`,
      yazi: `${g.getDate()} ${AYLAR[g.getMonth()]}`,
    })
  }
  return gunler
}

function saatleriHazirla() {
  const saatler = []
  for (let s = 8; s < 20; s++) saatler.push({ deger: `${ikiHane(s)}:00`, yazi: `${ikiHane(s)}:00` })
  return saatler
}

export default function RandevuAlEkrani({ navigation, route }) {
  const { usta } = route.params
  const { hata, bekliyor, calistir } = useIslem()
  const [odeme, setOdeme] = useState(null)
  const [kategori, setKategori] = useState(usta.categories[0]?.id)
  const [gunler] = useState(gunleriHazirla)
  const [gun, setGun] = useState(gunler[0].deger)
  const [saat, setSaat] = useState('09:00')
  const [il, setIl] = useState(usta.city || '')
  const [ilce, setIlce] = useState('')
  const [adres, setAdres] = useState('')
  const [aciklama, setAciklama] = useState('')
  const [kabul, setKabul] = useState(false)

  useEffect(() => {
    calistir(async () => setOdeme(await api('GET', '/payments/config')))
  }, [])

  function randevuAl() {
    calistir(async () => {
      if (odeme?.enabled && !kabul) throw new Error('Devam etmek için kapora koşulunu kabul et.')
      await api('POST', '/bookings', {
        providerId: usta.id,
        categoryId: kategori,
        scheduledAt: gun + 'T' + saat + ':00',
        city: il.trim(),
        district: ilce.trim(),
        addressLine: adres.trim(),
        description: aciklama.trim(),
        paymentTermsAccepted: kabul,
      })
      navigation.popTo('Ana', {
        screen: 'Randevularim',
        params: { mesaj: odeme?.enabled ? 'Randevun oluştu. Ustanın onaylayabilmesi için kaporayı öde.' : 'Randevun oluştu.' },
      })
    })
  }

  return (
    <Sayfa>
      <Text style={stil.baslik}>{usta.firstName} {usta.lastName}</Text>
      <View style={stil.kutu}>
        <Text style={stil.alanBaslik}>Hizmet</Text>
        <Secim secenekler={usta.categories.map(k => ({ deger: k.id, yazi: k.name }))} secili={kategori} sec={setKategori} />
        <Text style={stil.alanBaslik}>Gün</Text>
        <Secim secenekler={gunler} secili={gun} sec={setGun} />
        <Text style={stil.alanBaslik}>Saat</Text>
        <Secim secenekler={saatleriHazirla()} secili={saat} sec={setSaat} />
        <Alan baslik="İl" value={il} onChangeText={setIl} maxLength={60} />
        <Alan baslik="İlçe" value={ilce} onChangeText={setIlce} maxLength={60} />
        <Alan baslik="Açık adres" value={adres} onChangeText={setAdres} maxLength={255} />
        <Alan baslik="Yapılacak iş" value={aciklama} onChangeText={setAciklama} maxLength={1000} multiline />
        {odeme?.enabled && (
          <View style={stil.satir}>
            <Switch value={kabul} onValueChange={setKabul} accessibilityLabel="Kapora koşulunu kabul ediyorum" />
            <Text style={[stil.soluk, stil.esnek]}>
              {para(odeme.depositAmount)} kapora ödeyeceğimi ve kartımın iyzico'da saklanabileceğini kabul ediyorum.
              İş bitince usta ücreti girer, kapora düşülür. {odeme.approvalHours} saat içinde onaylamaz veya itiraz etmezsem
              kalan tutar kayıtlı kartımdan çekilir. Randevu reddedilir ya da iptal edilirse kapora iade edilir.
            </Text>
          </View>
        )}
        <Mesaj yazi={hata} hata />
        <Dugme yazi="Randevu Al" onPress={randevuAl} bekliyor={bekliyor} />
      </View>
    </Sayfa>
  )
}
