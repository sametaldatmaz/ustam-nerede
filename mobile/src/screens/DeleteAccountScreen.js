import { Ionicons } from '@expo/vector-icons'
import { useState } from 'react'
import { KeyboardAvoidingView, Platform, ScrollView, StyleSheet, Text, View } from 'react-native'
import { useSafeAreaInsets } from 'react-native-safe-area-context'
import InlineAlert from '../components/Alert'
import Button from '../components/Button'
import TextField from '../components/TextField'
import { useAuth } from '../context/AuthContext'
import { deleteAccount } from '../services/authService'
import { colors, font, radius, shadow, weight } from '../theme'
import confirmAction from '../utils/confirm'
import useStatusBar from '../utils/useStatusBar'

const ITEMS = [
  'Ad, soyad, e-posta, telefon ve şifreniz kalıcı olarak silinir.',
  'Kayıtlı adresleriniz silinir.',
  'Bekleyen ve onaylanmış randevularınız iptal edilir.',
  'Verdiğiniz puanlar ustanın ortalamasında anonim olarak ("Silinmiş K.") kalır.',
]

/** Hesap silme (Google Play zorunluluğu). Backend şifre onayı ister: DELETE /api/users/me */
export default function DeleteAccountScreen({ navigation }) {
  useStatusBar('dark')
  const insets = useSafeAreaInsets()
  const { logout } = useAuth()
  const [password, setPassword] = useState('')
  const [error, setError] = useState(null)
  const [submitting, setSubmitting] = useState(false)

  const submit = () => {
    if (!password) {
      setError('Hesabınızı silmek için şifrenizi girin.')
      return
    }
    setError(null)
    confirmAction({
      title: 'Hesabınız silinecek',
      message: 'Bu işlem geri alınamaz. Devam etmek istediğinize emin misiniz?',
      confirmText: 'Hesabımı sil',
      destructive: true,
      onConfirm: async () => {
        setSubmitting(true)
        try {
          await deleteAccount(password)
          // Oturum kapanınca RootNavigator giriş ekranına döner.
          await logout()
        } catch (e) {
          setError(e.fieldErrors?.password ?? e.message)
          setSubmitting(false)
        }
      },
    })
  }

  return (
    <KeyboardAvoidingView style={styles.flex} behavior={Platform.OS === 'ios' ? 'padding' : undefined}>
      <ScrollView contentContainerStyle={[styles.content, { paddingBottom: insets.bottom + 24 }]} keyboardShouldPersistTaps="handled">
        <View style={styles.hero}>
          <View style={styles.icon}>
            <Ionicons name="trash-outline" size={30} color={colors.danger} />
          </View>
          <Text style={styles.title}>Hesabımı sil</Text>
          <Text style={styles.text}>Hesabınızı sildiğinizde aşağıdakiler gerçekleşir:</Text>
        </View>

        <View style={styles.card}>
          {ITEMS.map((item) => (
            <View key={item} style={styles.item}>
              <Ionicons name="ellipse" size={7} color={colors.muted} style={{ marginTop: 7 }} />
              <Text style={styles.itemText}>{item}</Text>
            </View>
          ))}
        </View>

        <InlineAlert tone="error" message={error} />

        <TextField
          label="Şifreniz"
          icon="lock-closed-outline"
          placeholder="Onaylamak için şifrenizi girin"
          value={password}
          onChangeText={(t) => {
            setPassword(t)
            if (error) setError(null)
          }}
          secure
          autoCapitalize="none"
          returnKeyType="done"
          onSubmitEditing={submit}
        />
        <Button title="Hesabımı kalıcı olarak sil" icon="trash-outline" variant="danger" onPress={submit} loading={submitting} />
        <Button title="Vazgeç" variant="ghost" onPress={() => navigation.goBack()} style={{ marginTop: 6 }} />
      </ScrollView>
    </KeyboardAvoidingView>
  )
}

const styles = StyleSheet.create({
  flex: { flex: 1, backgroundColor: colors.background },
  content: { padding: 16 },
  hero: { alignItems: 'center', marginTop: 8, marginBottom: 16 },
  icon: { width: 64, height: 64, borderRadius: 32, backgroundColor: colors.dangerSoft, alignItems: 'center', justifyContent: 'center' },
  title: { fontSize: font.xxl, fontWeight: weight.heavy, color: colors.ink, marginTop: 14 },
  text: { fontSize: font.md, color: colors.muted, textAlign: 'center', marginTop: 6 },
  card: { backgroundColor: colors.surface, borderRadius: radius.lg, padding: 16, marginBottom: 16, ...shadow.sm },
  item: { flexDirection: 'row', gap: 10, marginBottom: 10 },
  itemText: { flex: 1, fontSize: font.sm, color: colors.text, lineHeight: 20 },
})
