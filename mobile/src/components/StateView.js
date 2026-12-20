import { Ionicons } from '@expo/vector-icons'
import { ActivityIndicator, StyleSheet, Text, View } from 'react-native'
import { colors, font, weight } from '../theme'
import Button from './Button'

/** Yükleniyor / boş / hata durumları için ortak görünüm. */
export function LoadingState({ message = 'Yükleniyor...' }) {
  return (
    <View style={styles.wrap}>
      <ActivityIndicator size="large" color={colors.teal500} />
      <Text style={styles.text}>{message}</Text>
    </View>
  )
}

export function EmptyState({ icon = 'file-tray-outline', title = 'Henüz kayıt bulunmuyor.', message, action }) {
  return (
    <View style={styles.wrap}>
      <View style={styles.iconCircle}>
        <Ionicons name={icon} size={30} color={colors.teal600} />
      </View>
      <Text style={styles.title}>{title}</Text>
      {message ? <Text style={styles.text}>{message}</Text> : null}
      {action ? <View style={styles.action}>{action}</View> : null}
    </View>
  )
}

export function ErrorState({ message, onRetry }) {
  return (
    <View style={styles.wrap}>
      <View style={[styles.iconCircle, styles.errorCircle]}>
        <Ionicons name="cloud-offline-outline" size={30} color={colors.danger} />
      </View>
      <Text style={styles.title}>Bir sorun oluştu</Text>
      <Text style={styles.text}>{message}</Text>
      {onRetry ? (
        <View style={styles.action}>
          <Button title="Tekrar dene" icon="refresh" variant="outline" size="md" onPress={onRetry} />
        </View>
      ) : null}
    </View>
  )
}

const styles = StyleSheet.create({
  wrap: { alignItems: 'center', justifyContent: 'center', paddingVertical: 48, paddingHorizontal: 28 },
  iconCircle: {
    width: 68,
    height: 68,
    borderRadius: 34,
    backgroundColor: colors.teal50,
    alignItems: 'center',
    justifyContent: 'center',
    marginBottom: 14,
  },
  errorCircle: { backgroundColor: colors.dangerSoft },
  title: { fontSize: font.lg, fontWeight: weight.bold, color: colors.ink, textAlign: 'center' },
  text: { fontSize: font.sm, color: colors.muted, textAlign: 'center', marginTop: 8, lineHeight: 20 },
  action: { marginTop: 18 },
})
