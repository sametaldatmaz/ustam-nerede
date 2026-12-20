import { useRef, useState } from 'react'
import { Linking, Pressable, StyleSheet, Text, View } from 'react-native'
import { PRIVACY_URL } from '../config/env'
import InlineAlert from '../components/Alert'
import AuthLayout from '../components/AuthLayout'
import Button from '../components/Button'
import TextField from '../components/TextField'
import { useAuth } from '../context/AuthContext'
import { colors, font, weight } from '../theme'
import { validateRegister } from '../utils/validation'

const EMPTY = { firstName: '', lastName: '', email: '', phone: '', password: '', passwordConfirm: '' }

export default function RegisterScreen({ navigation }) {
  const { register } = useAuth()
  const [form, setForm] = useState(EMPTY)
  const [errors, setErrors] = useState({})
  const [serverError, setServerError] = useState(null)
  const [submitting, setSubmitting] = useState(false)
  const refs = {
    lastName: useRef(null),
    email: useRef(null),
    phone: useRef(null),
    password: useRef(null),
    passwordConfirm: useRef(null),
  }

  const set = (key) => (value) => {
    setForm((f) => ({ ...f, [key]: value }))
    if (errors[key]) setErrors((e) => ({ ...e, [key]: undefined }))
  }
  const next = (key) => () => refs[key].current?.focus()

  const submit = async () => {
    const found = validateRegister(form)
    setErrors(found)
    setServerError(null)
    if (Object.keys(found).length) return
    setSubmitting(true)
    try {
      await register(form)
      // Kayıt başarılı: backend token döner, kullanıcı doğrudan içeri alınır.
    } catch (error) {
      setServerError(error.message)
      setErrors(error.fieldErrors ?? {})
      setSubmitting(false)
    }
  }

  return (
    <AuthLayout
      title="Hesap oluşturun"
      subtitle="Birkaç adımda kayıt olun, güvenilir ustalardan randevu alın."
      footer={
        <View style={styles.row}>
          <Text style={styles.muted}>Zaten hesabınız var mı? </Text>
          <Pressable onPress={() => navigation.goBack()} hitSlop={8}>
            <Text style={styles.link}>Giriş yapın</Text>
          </Pressable>
        </View>
      }
    >
      <InlineAlert tone="error" title="Kayıt tamamlanamadı" message={serverError} />
      <View style={styles.twoCol}>
        <TextField
          style={styles.col}
          label="Ad"
          placeholder="Adınız"
          value={form.firstName}
          onChangeText={set('firstName')}
          error={errors.firstName}
          autoComplete="given-name"
          returnKeyType="next"
          onSubmitEditing={next('lastName')}
        />
        <TextField
          ref={refs.lastName}
          style={styles.col}
          label="Soyad"
          placeholder="Soyadınız"
          value={form.lastName}
          onChangeText={set('lastName')}
          error={errors.lastName}
          autoComplete="family-name"
          returnKeyType="next"
          onSubmitEditing={next('email')}
        />
      </View>
      <TextField
        ref={refs.email}
        label="E-posta"
        icon="mail-outline"
        placeholder="ornek@eposta.com"
        value={form.email}
        onChangeText={set('email')}
        error={errors.email}
        keyboardType="email-address"
        autoCapitalize="none"
        autoComplete="email"
        returnKeyType="next"
        onSubmitEditing={next('phone')}
      />
      <TextField
        ref={refs.phone}
        label="Telefon (isteğe bağlı)"
        icon="call-outline"
        placeholder="05XX XXX XX XX"
        value={form.phone}
        onChangeText={set('phone')}
        error={errors.phone}
        keyboardType="phone-pad"
        autoComplete="tel"
        maxLength={20}
        returnKeyType="next"
        onSubmitEditing={next('password')}
      />
      <TextField
        ref={refs.password}
        label="Şifre"
        icon="lock-closed-outline"
        placeholder="En az 8 karakter"
        value={form.password}
        onChangeText={set('password')}
        error={errors.password}
        hint="En az 8 karakter; en az bir harf ve bir rakam."
        secure
        autoCapitalize="none"
        autoComplete="new-password"
        textContentType="newPassword"
        returnKeyType="next"
        onSubmitEditing={next('passwordConfirm')}
      />
      <TextField
        ref={refs.passwordConfirm}
        label="Şifre tekrar"
        icon="lock-closed-outline"
        placeholder="Şifrenizi tekrar girin"
        value={form.passwordConfirm}
        onChangeText={set('passwordConfirm')}
        error={errors.passwordConfirm}
        secure
        autoCapitalize="none"
        returnKeyType="go"
        onSubmitEditing={submit}
      />
      <Button title="Kayıt ol" icon="person-add-outline" onPress={submit} loading={submitting} style={styles.submit} />
      <Text style={styles.note}>
        Kayıt olarak{' '}
        <Text style={styles.noteLink} onPress={() => Linking.openURL(PRIVACY_URL)}>
          Gizlilik Politikası ve KVKK Aydınlatma Metni
        </Text>
        'ni okuduğunuzu kabul edersiniz.
      </Text>
      <Text style={styles.note}>Ustalar hesaplarını web sitesindeki usta başvurusu ile oluşturur.</Text>
    </AuthLayout>
  )
}

const styles = StyleSheet.create({
  row: { flexDirection: 'row', alignItems: 'center' },
  muted: { color: colors.muted, fontSize: font.md },
  link: { color: colors.teal600, fontSize: font.md, fontWeight: weight.bold },
  twoCol: { flexDirection: 'row', gap: 12 },
  col: { flex: 1 },
  submit: { marginTop: 6 },
  note: { fontSize: font.xs, color: colors.muted, textAlign: 'center', marginTop: 14, lineHeight: 17 },
  noteLink: { color: colors.teal600, fontWeight: weight.bold },
})
