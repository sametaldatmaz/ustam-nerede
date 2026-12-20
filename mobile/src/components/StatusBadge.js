import { Ionicons } from '@expo/vector-icons'
import { StyleSheet, Text, View } from 'react-native'
import { font, radius, weight } from '../theme'
import { BOOKING_STATUS } from '../utils/format'

export default function StatusBadge({ status }) {
  const s = BOOKING_STATUS[status] ?? { label: status, fg: '#5b6b82', bg: '#eef2f7', icon: 'ellipse-outline' }
  return (
    <View style={[styles.badge, { backgroundColor: s.bg }]}>
      <Ionicons name={s.icon} size={13} color={s.fg} />
      <Text style={[styles.text, { color: s.fg }]}>{s.label}</Text>
    </View>
  )
}

const styles = StyleSheet.create({
  badge: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 4,
    paddingHorizontal: 10,
    paddingVertical: 5,
    borderRadius: radius.pill,
    alignSelf: 'flex-start',
  },
  text: { fontSize: font.xs, fontWeight: weight.bold },
})
