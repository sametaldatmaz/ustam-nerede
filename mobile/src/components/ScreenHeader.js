import { StyleSheet, Text, View } from 'react-native'
import { useSafeAreaInsets } from 'react-native-safe-area-context'
import { colors, font, weight } from '../theme'

/** Sekme ekranlarının üst başlığı. */
export default function ScreenHeader({ title, subtitle, right }) {
  const insets = useSafeAreaInsets()
  return (
    <View style={[styles.wrap, { paddingTop: insets.top + 14 }]}>
      <View style={styles.body}>
        <Text style={styles.title}>{title}</Text>
        {subtitle ? <Text style={styles.subtitle}>{subtitle}</Text> : null}
      </View>
      {right}
    </View>
  )
}

const styles = StyleSheet.create({
  wrap: {
    flexDirection: 'row',
    alignItems: 'flex-end',
    paddingHorizontal: 20,
    paddingBottom: 14,
    backgroundColor: colors.background,
  },
  body: { flex: 1 },
  title: { fontSize: font.xxl, fontWeight: weight.heavy, color: colors.ink, letterSpacing: -0.5 },
  subtitle: { fontSize: font.sm, color: colors.muted, marginTop: 4 },
})
