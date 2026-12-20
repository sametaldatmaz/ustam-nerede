import { StyleSheet, Text, View } from 'react-native'
import Svg, { Circle, Defs, LinearGradient, Path, Stop } from 'react-native-svg'
import { colors, weight } from '../theme'

/** Marka işareti: konum iğnesi içinde anahtar (usta + nerede). Web'deki LogoMark ile aynı. */
export function LogoMark({ size = 40 }) {
  return (
    <Svg width={size} height={size} viewBox="0 0 40 40">
      <Defs>
        <LinearGradient id="um-pin" x1="0" y1="0" x2="1" y2="1">
          <Stop offset="0" stopColor="#2dd4bf" />
          <Stop offset="1" stopColor="#0b9488" />
        </LinearGradient>
      </Defs>
      <Path d="M20 2C12.3 2 6 8.1 6 15.7 6 26 20 38 20 38s14-12 14-22.3C34 8.1 27.7 2 20 2Z" fill="url(#um-pin)" />
      <Circle cx="20" cy="15.5" r="8.6" fill="#0a1f3d" />
      <Path
        d="M23.9 11.2a3.6 3.6 0 0 0-4.6 4.4l-4.1 4.1a1.3 1.3 0 0 0 1.8 1.8l4.1-4.1a3.6 3.6 0 0 0 4.4-4.6l-2 2-1.7-.4-.4-1.7 2-2Z"
        fill="#fff"
      />
    </Svg>
  )
}

export default function Logo({ size = 36, inverted = false, fontSize = 20 }) {
  return (
    <View style={styles.row}>
      <LogoMark size={size} />
      <Text style={[styles.text, { fontSize, color: inverted ? '#fff' : colors.navy900 }]}>
        Ustam Nerede<Text style={styles.q}>?</Text>
      </Text>
    </View>
  )
}

const styles = StyleSheet.create({
  row: { flexDirection: 'row', alignItems: 'center', gap: 8 },
  text: { fontWeight: weight.heavy, letterSpacing: -0.4 },
  q: { color: colors.teal500 },
})
