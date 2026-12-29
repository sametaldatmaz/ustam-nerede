import { useEffect, useState } from 'react'
import { Text, View } from 'react-native'
import { api } from '../api'
import { Dugme, Fotograf, Mesaj, Sayfa, stil } from '../parcalar'
import { tarih, useIslem } from '../yardimci'

export default function UstaEkrani({ navigation, route }) {
  const { id } = route.params
  const { hata, bekliyor, calistir } = useIslem()
  const [usta, setUsta] = useState(null)
  const [yorumlar, setYorumlar] = useState([])

  function ustayiGetir() {
    calistir(async () => {
      setUsta(await api('GET', '/providers/' + id))
      const sonuc = await api('GET', '/providers/' + id + '/reviews?size=50')
      setYorumlar(sonuc.content)
    })
  }

  useEffect(ustayiGetir, [id])

  return (
    <Sayfa yenile={ustayiGetir} bekliyor={bekliyor}>
      <Mesaj yazi={hata} hata />
      {usta && (
        <>
          <View style={stil.kutu}>
            <Fotograf usta={usta} boyut={96} />
            <Text style={stil.baslik}>{usta.firstName} {usta.lastName}</Text>
            <Text style={stil.etiket}>{usta.headline || 'Usta'}</Text>
            <Text style={stil.yazi}>Konum: {usta.city} / {usta.district}</Text>
            <Text style={stil.yazi}>Deneyim: {usta.experienceYears == null ? 'Belirtilmemiş' : usta.experienceYears + ' yıl'}</Text>
            <Text style={stil.yazi}>Hizmetler: {usta.categories.map(k => k.name).join(', ')}</Text>
            {usta.bio && <Text style={stil.yazi}>{usta.bio}</Text>}
            {usta.available
              ? <Dugme yazi="Randevu Al" onPress={() => navigation.navigate('RandevuAl', { usta })} />
              : <Mesaj yazi="Bu usta şu an müsait değil." hata />}
          </View>
          <Text style={stil.altBaslik}>Yorumlar</Text>
          {yorumlar.length === 0 && <Text style={stil.soluk}>Henüz yorum yok.</Text>}
          {yorumlar.map(y => (
            <View key={y.id} style={stil.kutu}>
              <Text style={stil.altBaslik}>★ {y.rating}</Text>
              <Text style={stil.soluk}>{y.customerName} · {tarih(y.createdAt)}</Text>
              {y.comment && <Text style={stil.yazi}>{y.comment}</Text>}
            </View>
          ))}
        </>
      )}
    </Sayfa>
  )
}
