import { useHeaderHeight } from '@react-navigation/elements'
import {
  ActivityIndicator, Image, KeyboardAvoidingView, Pressable, RefreshControl, ScrollView, StyleSheet, Text, TextInput, View,
} from 'react-native'
import { ADRES } from './api'

export const MAVI = '#2563eb'

export function Sayfa({ children, yenile, bekliyor = false }) {
  const ustBosluk = useHeaderHeight()
  return (
    <KeyboardAvoidingView style={stil.sayfa} behavior="padding" keyboardVerticalOffset={ustBosluk}>
      <ScrollView
        contentContainerStyle={stil.icerik}
        keyboardShouldPersistTaps="handled"
        refreshControl={yenile && <RefreshControl refreshing={bekliyor} onRefresh={yenile} />}
      >
        {children}
      </ScrollView>
    </KeyboardAvoidingView>
  )
}

export function Dugme({ yazi, onPress, renk = MAVI, bekliyor }) {
  return (
    <Pressable
      accessibilityRole="button"
      style={({ pressed }) => [stil.dugme, { backgroundColor: renk, opacity: pressed || bekliyor ? 0.6 : 1 }]}
      onPress={onPress}
      disabled={bekliyor}
    >
      {bekliyor ? <ActivityIndicator color="white" /> : <Text style={stil.dugmeYazi}>{yazi}</Text>}
    </Pressable>
  )
}

export function Alan({ baslik, ...ozellikler }) {
  return (
    <View style={stil.alan}>
      <Text style={stil.alanBaslik}>{baslik}</Text>
      <TextInput
        accessibilityLabel={baslik}
        placeholderTextColor="#6b7280"
        style={[stil.girdi, ozellikler.multiline && stil.cokSatir]}
        {...ozellikler}
      />
    </View>
  )
}

export function Secim({ secenekler, secili, sec }) {
  return (
    <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={stil.secimler} keyboardShouldPersistTaps="handled">
      {secenekler.map(({ deger, yazi }) => (
        <Pressable
          key={String(deger)}
          accessibilityRole="button"
          accessibilityState={{ selected: deger === secili }}
          style={[stil.secim, deger === secili && stil.secili]}
          onPress={() => sec(deger)}
        >
          <Text style={deger === secili ? stil.seciliYazi : stil.yazi}>{yazi}</Text>
        </Pressable>
      ))}
    </ScrollView>
  )
}

export function Mesaj({ yazi, hata }) {
  if (!yazi) return null
  return <Text style={[stil.mesaj, hata && stil.hata]}>{yazi}</Text>
}

export function Fotograf({ usta, boyut = 64 }) {
  const olcu = { width: boyut, height: boyut, borderRadius: boyut / 2 }
  if (usta.photoUrl) {
    const adres = usta.photoUrl.startsWith('/') ? ADRES + usta.photoUrl : usta.photoUrl
    return <Image source={{ uri: adres }} style={olcu} />
  }
  return (
    <View style={[stil.harfler, olcu]}>
      <Text style={stil.harfYazi}>{usta.firstName[0] + usta.lastName[0]}</Text>
    </View>
  )
}

export const stil = StyleSheet.create({
  sayfa: { flex: 1, backgroundColor: '#f4f6f9' },
  icerik: { padding: 16, gap: 12, paddingBottom: 40 },
  kutu: { backgroundColor: 'white', borderRadius: 10, padding: 16, gap: 10 },
  satir: { flexDirection: 'row', alignItems: 'center', gap: 12 },
  esnek: { flex: 1, gap: 2 },
  baslik: { fontSize: 24, fontWeight: 'bold', color: '#243447' },
  altBaslik: { fontSize: 18, fontWeight: 'bold', color: '#243447' },
  yazi: { fontSize: 16, color: '#1f2937', lineHeight: 23 },
  soluk: { fontSize: 14, color: '#5b6472', lineHeight: 20 },
  baglanti: { fontSize: 16, color: MAVI, paddingVertical: 10 },
  etiket: { alignSelf: 'flex-start', backgroundColor: '#dbeafe', color: '#1e40af', fontWeight: 'bold', fontSize: 14, borderRadius: 6, paddingHorizontal: 8, paddingVertical: 3 },
  dugme: { borderRadius: 8, minHeight: 48, paddingHorizontal: 16, alignItems: 'center', justifyContent: 'center' },
  dugmeYazi: { color: 'white', fontSize: 16, fontWeight: 'bold' },
  alan: { gap: 4 },
  alanBaslik: { fontSize: 15, fontWeight: 'bold', color: '#374151' },
  girdi: { backgroundColor: 'white', borderWidth: 1, borderColor: '#9ca3af', borderRadius: 8, minHeight: 48, paddingHorizontal: 12, fontSize: 16, color: '#1f2937' },
  cokSatir: { minHeight: 90, paddingTop: 12, textAlignVertical: 'top' },
  secimler: { gap: 8 },
  secim: { backgroundColor: 'white', borderWidth: 1, borderColor: '#9ca3af', borderRadius: 8, minHeight: 44, paddingHorizontal: 14, justifyContent: 'center' },
  secili: { backgroundColor: MAVI, borderColor: MAVI },
  seciliYazi: { fontSize: 16, color: 'white', fontWeight: 'bold' },
  mesaj: { backgroundColor: '#dcfce7', color: '#166534', borderRadius: 8, padding: 12, fontSize: 15 },
  hata: { backgroundColor: '#fee2e2', color: '#991b1b' },
  harfler: { backgroundColor: '#dbeafe', alignItems: 'center', justifyContent: 'center' },
  harfYazi: { color: '#1e40af', fontSize: 20, fontWeight: 'bold' },
})
