import { LinearGradient } from 'expo-linear-gradient'
import { KeyboardAvoidingView, Platform, ScrollView, StyleSheet, Text, View } from 'react-native'
import { useSafeAreaInsets } from 'react-native-safe-area-context'
import { colors, font, radius, weight } from '../theme'
import Logo from './Logo'
import useStatusBar from '../utils/useStatusBar'

/** Giriş / kayıt ekranlarının ortak düzeni: lacivert üst bant + beyaz form kartı. */
export default function AuthLayout({ title, subtitle, children, footer }) {
  useStatusBar('light')
  const insets = useSafeAreaInsets()
  return (
    <KeyboardAvoidingView style={styles.flex} behavior={Platform.OS === 'ios' ? 'padding' : undefined}>
      <ScrollView
        style={styles.flex}
        contentContainerStyle={[styles.content, { paddingBottom: insets.bottom + 24 }]}
        keyboardShouldPersistTaps="handled"
        bounces={false}
      >
        <LinearGradient colors={[colors.navy950, colors.navy800]} style={[styles.hero, { paddingTop: insets.top + 28 }]}>
          <View style={styles.glow} />
          <Logo inverted size={38} fontSize={22} />
          <Text style={styles.title}>{title}</Text>
          {subtitle ? <Text style={styles.subtitle}>{subtitle}</Text> : null}
        </LinearGradient>
        <View style={styles.card}>{children}</View>
        {footer ? <View style={styles.footer}>{footer}</View> : null}
      </ScrollView>
    </KeyboardAvoidingView>
  )
}

const styles = StyleSheet.create({
  flex: { flex: 1, backgroundColor: colors.background },
  content: { flexGrow: 1 },
  hero: { paddingHorizontal: 24, paddingBottom: 64, overflow: 'hidden' },
  glow: {
    position: 'absolute',
    right: -60,
    top: -40,
    width: 220,
    height: 220,
    borderRadius: 110,
    backgroundColor: 'rgba(20,184,166,0.18)',
  },
  title: { color: '#fff', fontSize: font.hero, fontWeight: weight.heavy, marginTop: 28, letterSpacing: -0.6 },
  subtitle: { color: 'rgba(255,255,255,0.7)', fontSize: font.md, marginTop: 8, lineHeight: 22 },
  card: {
    marginTop: -36,
    marginHorizontal: 16,
    backgroundColor: colors.surface,
    borderRadius: radius.xl,
    padding: 20,
    paddingTop: 24,
    shadowColor: colors.navy800,
    shadowOpacity: 0.12,
    shadowRadius: 20,
    shadowOffset: { width: 0, height: 10 },
    elevation: 6,
  },
  footer: { alignItems: 'center', marginTop: 22, paddingHorizontal: 24 },
})
