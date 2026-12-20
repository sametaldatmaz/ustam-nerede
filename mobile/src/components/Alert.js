import { Ionicons } from '@expo/vector-icons'
import { StyleSheet, Text, View } from 'react-native'
import { colors, font, radius, weight } from '../theme'

const TONES = {
  error: { bg: colors.dangerSoft, fg: colors.danger, icon: 'alert-circle' },
  success: { bg: colors.successSoft, fg: colors.success, icon: 'checkmark-circle' },
  info: { bg: colors.infoSoft, fg: colors.info, icon: 'information-circle' },
  warning: { bg: colors.warningSoft, fg: colors.warning, icon: 'warning' },
}

/** Form içi bilgi / hata kutusu. */
export default function InlineAlert({ tone = 'error', title, message, style }) {
  // Mesaj yoksa kutu gösterilmez (başlık tek başına gösterilmez).
  if (!message) return null
  const t = TONES[tone]
  return (
    <View style={[styles.box, { backgroundColor: t.bg }, style]}>
      <Ionicons name={t.icon} size={19} color={t.fg} style={styles.icon} />
      <View style={styles.body}>
        {title ? <Text style={[styles.title, { color: t.fg }]}>{title}</Text> : null}
        {message ? <Text style={[styles.text, { color: t.fg }]}>{message}</Text> : null}
      </View>
    </View>
  )
}

const styles = StyleSheet.create({
  box: { flexDirection: 'row', gap: 10, padding: 12, borderRadius: radius.md, marginBottom: 16 },
  icon: { marginTop: 1 },
  body: { flex: 1 },
  title: { fontSize: font.sm, fontWeight: weight.bold, marginBottom: 2 },
  text: { fontSize: font.sm, lineHeight: 19 },
})
