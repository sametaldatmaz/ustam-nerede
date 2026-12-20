import { useRef, useState } from 'react'
import { Pressable, StyleSheet, Text, View } from 'react-native'
import InlineAlert from '../components/Alert'
import AuthLayout from '../components/AuthLayout'
import Button from '../components/Button'
import ConnectionCheck from '../components/ConnectionCheck'
import TextField from '../components/TextField'
import { useAuth } from '../context/AuthContext'
import { colors, font, weight } from '../theme'
import { validateLogin } from '../utils/validation'

export default function LoginScreen({ navigation }) {
  const { login } = useAuth()
  const [form, setForm] = useState({ email: '', password: '' })
  const [errors, setErrors] = useState({})
  const [serverError, setServerError] = useState(null)
  const [submitting, setSubmitting] = useState(false)
  const passwordRef = useRef(null)

  const set = (key) => (value) => {
    setForm((f) => ({ ...f, [key]: value }))
    if (errors[key]) setErrors((e) => ({ ...e, [key]: undefined }))
  }

  const submit = async () => {
    const found = validateLogin(form)
    setErrors(found)
    setServerError(null)
    if (Object.keys(found).length) return
    setSubmitting(true)
    try {
      await login(form)
      // Başarılı girişte RootNavigator ana sekmelere geçer.
    } catch (error) {
      setServerError(error.message)
      setErrors(error.fieldErrors ?? {})
      setSubmitting(false)
    }
  }

  return (
    <AuthLayout
      title="Tekrar hoş geldiniz"
      subtitle="Hesabınıza giriş yapın, ustanızı bulun ve randevunuzu oluşturun."
      footer={
        <>
          <View style={styles.row}>
            <Text style={styles.muted}>Hesabınız yok mu? </Text>
            <Pressable onPress={() => navigation.navigate('Register')} hitSlop={8}>
              <Text style={styles.link}>Kayıt olun</Text>
            </Pressable>
          </View>
          <ConnectionCheck />
        </>
      }
    >
      <InlineAlert tone="error" title="Giriş yapılamadı" message={serverError} />
      <TextField
        label="E-posta"
        icon="mail-outline"
        placeholder="ornek@eposta.com"
        value={form.email}
        onChangeText={set('email')}
        error={errors.email}
        keyboardType="email-address"
        autoCapitalize="none"
        autoComplete="email"
        textContentType="emailAddress"
        returnKeyType="next"
        onSubmitEditing={() => passwordRef.current?.focus()}
      />
      <TextField
        ref={passwordRef}
        label="Şifre"
        icon="lock-closed-outline"
        placeholder="Şifreniz"
        value={form.password}
        onChangeText={set('password')}
        error={errors.password}
        secure
        autoCapitalize="none"
        autoComplete="password"
        textContentType="password"
        returnKeyType="go"
        onSubmitEditing={submit}
      />
      <Pressable style={styles.forgot} onPress={() => navigation.navigate('ForgotPassword')} hitSlop={8}>
        <Text style={styles.link}>Şifremi unuttum</Text>
      </Pressable>
      <Button title="Giriş yap" iconRight="arrow-forward" onPress={submit} loading={submitting} />
    </AuthLayout>
  )
}

const styles = StyleSheet.create({
  row: { flexDirection: 'row', alignItems: 'center' },
  muted: { color: colors.muted, fontSize: font.md },
  link: { color: colors.teal600, fontSize: font.md, fontWeight: weight.bold },
  forgot: { alignSelf: 'flex-end', marginTop: -4, marginBottom: 18 },
})
