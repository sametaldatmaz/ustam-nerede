import { StyleSheet, Text } from 'react-native'
import InlineAlert from '../components/Alert'
import AuthLayout from '../components/AuthLayout'
import Button from '../components/Button'
import { colors, font } from '../theme'

/**
 * Şifremi unuttum görünümü. Backend'de şifre sıfırlama endpoint'i olmadığı için
 * sahte bir "e-posta gönderildi" akışı yapılmaz; kullanıcı bilgilendirilir.
 */
export default function ForgotPasswordScreen({ navigation }) {
  return (
    <AuthLayout title="Şifremi unuttum" subtitle="Hesabınıza yeniden erişmek için aşağıdaki adımları izleyin.">
      <InlineAlert
        tone="info"
        title="Şifre sıfırlama henüz çevrimiçi değil"
        message="Ustam Nerede şu an uygulama üzerinden otomatik şifre sıfırlama sunmuyor."
      />
      <Text style={styles.text}>
        Şifrenizi yenilemek için kayıtlı e-posta adresinizle platform yöneticisine başvurun. Hesabınız doğrulandıktan
        sonra yeni şifrenizle giriş yapabilirsiniz.
      </Text>
      <Button title="Girişe dön" icon="arrow-back" variant="outline" onPress={() => navigation.goBack()} />
    </AuthLayout>
  )
}

const styles = StyleSheet.create({
  text: { fontSize: font.md, color: colors.text, lineHeight: 23, marginBottom: 20 },
})
