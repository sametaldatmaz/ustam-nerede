import { MaterialCommunityIcons, Ionicons } from '@expo/vector-icons'
import { Pressable, StyleSheet, Text, View } from 'react-native'
import { getCategoryVisual } from '../data/categoryVisuals'
import { colors, font, radius, shadow, weight } from '../theme'

/** Ana sayfadaki kare kategori kutusu. */
export function CategoryTile({ category, onPress }) {
  const v = getCategoryVisual(category.name)
  return (
    <Pressable onPress={onPress} style={({ pressed }) => [styles.tile, pressed && styles.pressed]}>
      <View style={[styles.iconBox, { backgroundColor: `${v.tint}1f` }]}>
        <MaterialCommunityIcons name={v.icon} size={26} color={v.tint} />
      </View>
      <Text style={styles.tileName} numberOfLines={2}>
        {category.name}
      </Text>
    </Pressable>
  )
}

/** Kategoriler sekmesindeki geniş satır. */
export function CategoryRow({ category, onPress }) {
  const v = getCategoryVisual(category.name)
  return (
    <Pressable onPress={onPress} style={({ pressed }) => [styles.row, pressed && styles.pressed]}>
      <View style={[styles.rowIcon, { backgroundColor: `${v.tint}1f` }]}>
        <MaterialCommunityIcons name={v.icon} size={28} color={v.tint} />
      </View>
      <View style={styles.rowBody}>
        <Text style={styles.rowName}>{category.name}</Text>
        {category.description ? (
          <Text style={styles.rowDesc} numberOfLines={2}>
            {category.description}
          </Text>
        ) : null}
      </View>
      <Ionicons name="chevron-forward" size={20} color={colors.subtle} />
    </Pressable>
  )
}

const styles = StyleSheet.create({
  tile: {
    width: '23%',
    alignItems: 'center',
    paddingVertical: 14,
    paddingHorizontal: 4,
    borderRadius: radius.lg,
    backgroundColor: colors.surface,
    marginBottom: 12,
    ...shadow.sm,
  },
  iconBox: { width: 50, height: 50, borderRadius: 16, alignItems: 'center', justifyContent: 'center', marginBottom: 8 },
  tileName: { fontSize: 11.5, fontWeight: weight.semibold, color: colors.text, textAlign: 'center', lineHeight: 15 },
  pressed: { opacity: 0.8, transform: [{ scale: 0.97 }] },
  row: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 14,
    padding: 14,
    borderRadius: radius.lg,
    backgroundColor: colors.surface,
    marginBottom: 12,
    ...shadow.sm,
  },
  rowIcon: { width: 56, height: 56, borderRadius: 18, alignItems: 'center', justifyContent: 'center' },
  rowBody: { flex: 1 },
  rowName: { fontSize: font.md, fontWeight: weight.bold, color: colors.ink },
  rowDesc: { fontSize: font.sm, color: colors.muted, marginTop: 3, lineHeight: 18 },
})
