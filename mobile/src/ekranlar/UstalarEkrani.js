import { useEffect, useState } from 'react'
import { Pressable, Text, View } from 'react-native'
import { api } from '../api'
import { Alan, Fotograf, Mesaj, Sayfa, Secim, stil } from '../parcalar'
import { useIslem } from '../yardimci'

export default function UstalarEkrani({ navigation }) {
  const { hata, bekliyor, calistir } = useIslem()
  const [kategoriler, setKategoriler] = useState([])
  const [kategori, setKategori] = useState('')
  const [il, setIl] = useState('')
  const [ustalar, setUstalar] = useState(null)

  function ustalariGetir() {
    calistir(async () => {
      setKategoriler(await api('GET', '/categories'))
      let yol = '/providers?size=50'
      if (kategori) yol += '&categoryId=' + kategori
      if (il.trim()) yol += '&city=' + encodeURIComponent(il.trim())
      const sonuc = await api('GET', yol)
      setUstalar(sonuc.content)
    })
  }

  useEffect(ustalariGetir, [kategori])

  return (
    <Sayfa yenile={ustalariGetir} bekliyor={bekliyor}>
      <Secim
        secenekler={[{ deger: '', yazi: 'Tümü' }, ...kategoriler.map(k => ({ deger: k.id, yazi: k.name }))]}
        secili={kategori}
        sec={setKategori}
      />
      <Alan baslik="İl" value={il} onChangeText={setIl} placeholder="Örn. İstanbul" returnKeyType="search" onSubmitEditing={ustalariGetir} />
      <Mesaj yazi={hata} hata />
      {ustalar?.length === 0 && <Text style={stil.yazi}>Bu seçime uygun usta yok.</Text>}
      {ustalar?.map(u => (
        <Pressable key={u.id} accessibilityRole="button" style={[stil.kutu, stil.satir]} onPress={() => navigation.navigate('Usta', { id: u.id })}>
          <Fotograf usta={u} />
          <View style={stil.esnek}>
            <Text style={stil.altBaslik}>{u.firstName} {u.lastName}</Text>
            <Text style={stil.yazi}>{u.headline || 'Usta'}</Text>
            <Text style={stil.soluk}>{u.city} / {u.district}</Text>
            <Text style={stil.soluk}>{u.reviewCount ? `★ ${u.averageRating} (${u.reviewCount} yorum)` : 'Henüz yorum yok'}</Text>
          </View>
        </Pressable>
      ))}
    </Sayfa>
  )
}
