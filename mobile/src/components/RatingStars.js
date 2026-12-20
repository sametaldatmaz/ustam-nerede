import { Ionicons } from '@expo/vector-icons'
import { Pressable, StyleSheet, View } from 'react-native'
import { colors } from '../theme'

/** Puan yıldızları. onChange verilirse seçilebilir (1-5). */
export default function RatingStars({ value = 0, size = 14, onChange, gap = 2 }) {
  return (
    <View style={[styles.row, { gap }]}>
      {[1, 2, 3, 4, 5].map((n) => {
        const name = value >= n ? 'star' : value >= n - 0.5 ? 'star-half' : 'star-outline'
        const star = <Ionicons name={name} size={size} color={value >= n - 0.5 ? colors.star : colors.subtle} />
        return onChange ? (
          <Pressable key={n} onPress={() => onChange(n)} hitSlop={6} accessibilityLabel={`${n} yıldız`}>
            {star}
          </Pressable>
        ) : (
          <View key={n}>{star}</View>
        )
      })}
    </View>
  )
}

const styles = StyleSheet.create({ row: { flexDirection: 'row', alignItems: 'center' } })
