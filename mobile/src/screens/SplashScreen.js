import { LinearGradient } from 'expo-linear-gradient'
import { StatusBar } from 'expo-status-bar'
import { useEffect, useRef } from 'react'
import { ActivityIndicator, Animated, StyleSheet, Text, View } from 'react-native'
import { LogoMark } from '../components/Logo'
import { colors, font, weight } from '../theme'

/** Açılış ekranı: saklı oturum okunurken logo ve kısa animasyon gösterilir. */
export default function SplashScreen() {
  const scale = useRef(new Animated.Value(0.7)).current
  const opacity = useRef(new Animated.Value(0)).current

  useEffect(() => {
    Animated.parallel([
      Animated.spring(scale, { toValue: 1, friction: 5, tension: 60, useNativeDriver: true }),
      Animated.timing(opacity, { toValue: 1, duration: 450, useNativeDriver: true }),
    ]).start()
  }, [scale, opacity])

  return (
    <LinearGradient colors={[colors.navy950, colors.navy900, colors.navy800]} style={styles.wrap}>
      <StatusBar style="light" />
      <Animated.View style={[styles.center, { opacity, transform: [{ scale }] }]}>
        <View style={styles.markBox}>
          <LogoMark size={76} />
        </View>
        <Text style={styles.title}>
          Ustam Nerede<Text style={{ color: colors.teal400 }}>?</Text>
        </Text>
        <Text style={styles.tagline}>Güvenilir usta, bir tık uzağında</Text>
      </Animated.View>
      <ActivityIndicator color={colors.teal400} style={styles.spinner} />
    </LinearGradient>
  )
}

const styles = StyleSheet.create({
  wrap: { flex: 1, alignItems: 'center', justifyContent: 'center' },
  center: { alignItems: 'center' },
  markBox: {
    width: 116,
    height: 116,
    borderRadius: 36,
    backgroundColor: 'rgba(255,255,255,0.06)',
    borderWidth: 1,
    borderColor: 'rgba(45,212,191,0.25)',
    alignItems: 'center',
    justifyContent: 'center',
    marginBottom: 22,
  },
  title: { color: '#fff', fontSize: 32, fontWeight: weight.heavy, letterSpacing: -0.8 },
  tagline: { color: 'rgba(255,255,255,0.65)', fontSize: font.md, marginTop: 8 },
  spinner: { position: 'absolute', bottom: 70 },
})
