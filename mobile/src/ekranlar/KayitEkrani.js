import { useState } from 'react'
import { View } from 'react-native'
import { api } from '../api'
import { useOturum } from '../oturum'
import { Alan, Dugme, Mesaj, Sayfa, stil } from '../parcalar'
import { useIslem } from '../yardimci'

export default function KayitEkrani() {
  const { girisTamam } = useOturum()
  const { hata, bekliyor, calistir } = useIslem()
  const [ad, setAd] = useState('')
  const [soyad, setSoyad] = useState('')
  const [eposta, setEposta] = useState('')
  const [telefon, setTelefon] = useState('')
  const [sifre, setSifre] = useState('')

  function kayitOl() {
    calistir(async () => {
      const sonuc = await api('POST', '/auth/register', {
        firstName: ad.trim(),
        lastName: soyad.trim(),
        email: eposta.trim(),
        phone: telefon.trim() || null,
        password: sifre,
        role: 'CUSTOMER',
      })
      await girisTamam(sonuc)
    })
  }

  return (
    <Sayfa>
      <Mesaj yazi={hata} hata />
      <View style={stil.kutu}>
        <Alan baslik="Ad" value={ad} onChangeText={setAd} />
        <Alan baslik="Soyad" value={soyad} onChangeText={setSoyad} />
        <Alan baslik="E-posta" value={eposta} onChangeText={setEposta} keyboardType="email-address" autoCapitalize="none" />
        <Alan baslik="Telefon (isteğe bağlı)" value={telefon} onChangeText={setTelefon} keyboardType="phone-pad" />
        <Alan baslik="Şifre (en az 8 karakter, harf ve rakam)" value={sifre} onChangeText={setSifre} secureTextEntry autoCapitalize="none" />
        <Dugme yazi="Üye Ol" onPress={kayitOl} bekliyor={bekliyor} />
      </View>
    </Sayfa>
  )
}
