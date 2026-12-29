import { useState } from 'react'
import { Text, View } from 'react-native'
import { api } from '../api'
import { useOturum } from '../oturum'
import { Alan, Dugme, Mesaj, Sayfa, stil } from '../parcalar'
import { useIslem } from '../yardimci'

export default function GirisEkrani({ navigation }) {
  const { girisTamam } = useOturum()
  const { hata, bekliyor, calistir } = useIslem()
  const [eposta, setEposta] = useState('')
  const [sifre, setSifre] = useState('')

  function girisYap() {
    calistir(async () => {
      const sonuc = await api('POST', '/auth/login', { email: eposta.trim(), password: sifre })
      if (sonuc.user.role !== 'CUSTOMER') {
        throw new Error('Mobil uygulama müşteriler içindir. Usta ve admin girişi web sitesinden yapılır.')
      }
      await girisTamam(sonuc)
    })
  }

  return (
    <Sayfa>
      <Text style={stil.baslik}>Hoş geldin</Text>
      <Text style={stil.yazi}>Usta bulmak ve randevu almak için giriş yap.</Text>
      <Mesaj yazi={hata} hata />
      <View style={stil.kutu}>
        <Alan baslik="E-posta" value={eposta} onChangeText={setEposta} keyboardType="email-address" autoCapitalize="none" autoComplete="email" />
        <Alan baslik="Şifre" value={sifre} onChangeText={setSifre} secureTextEntry autoCapitalize="none" autoComplete="current-password" />
        <Dugme yazi="Giriş Yap" onPress={girisYap} bekliyor={bekliyor} />
      </View>
      <Text style={stil.baglanti} accessibilityRole="link" onPress={() => navigation.navigate('Kayit')}>Hesabın yok mu? Üye ol</Text>
    </Sayfa>
  )
}
