import { useState } from 'react'
import { Linking, Text, View } from 'react-native'
import { ADRES, api } from '../api'
import { useOturum } from '../oturum'
import { Alan, Dugme, Mesaj, Sayfa, stil } from '../parcalar'
import { onayIste, useIslem } from '../yardimci'

export default function ProfilEkrani() {
  const { kisi, cikis } = useOturum()
  const { hata, bekliyor, calistir } = useIslem()
  const [silAcik, setSilAcik] = useState(false)
  const [sifre, setSifre] = useState('')

  function hesabiSil() {
    onayIste('Hesabımı sil', 'Hesabın kalıcı olarak silinsin mi?', () =>
      calistir(async () => {
        await api('DELETE', '/users/me', { password: sifre })
        await cikis()
      }))
  }

  return (
    <Sayfa>
      <View style={stil.kutu}>
        <Text style={stil.baslik}>{kisi.firstName} {kisi.lastName}</Text>
        <Text style={stil.yazi}>{kisi.email}</Text>
        <Text style={stil.yazi}>Telefon: {kisi.phone || 'Eklenmemiş'}</Text>
        <Dugme yazi="Çıkış Yap" onPress={cikis} />
      </View>
      <Text style={stil.baglanti} accessibilityRole="link" onPress={() => Linking.openURL(ADRES + '/gizlilik.html')}>Gizlilik politikası</Text>
      <Text style={stil.baglanti} accessibilityRole="button" onPress={() => setSilAcik(!silAcik)}>Hesabımı sil</Text>
      {silAcik && (
        <View style={stil.kutu}>
          <Text style={stil.yazi}>Kişisel bilgilerin silinir ve açık randevuların iptal edilir. Bu işlem geri alınamaz.</Text>
          <Mesaj yazi={hata} hata />
          <Alan baslik="Şifren" value={sifre} onChangeText={setSifre} secureTextEntry autoCapitalize="none" />
          <Dugme yazi="Hesabımı kalıcı olarak sil" renk="#b91c1c" onPress={hesabiSil} bekliyor={bekliyor} />
        </View>
      )}
    </Sayfa>
  )
}
