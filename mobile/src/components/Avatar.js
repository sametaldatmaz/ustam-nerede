import { useState } from 'react'
import { Image, StyleSheet, Text, View } from 'react-native'
import { colors, weight } from '../theme'
import { initials } from '../utils/text'

/** Profil fotoğrafı; fotoğraf yoksa veya yüklenemezse baş harfler gösterilir. */
export default function Avatar({ uri, firstName, lastName, size = 56, rounded = true, style }) {
  const [failed, setFailed] = useState(false)
  const r = rounded ? size / 2 : size * 0.28
  if (uri && !failed) {
    return (
      <Image
        source={{ uri }}
        onError={() => setFailed(true)}
        style={[{ width: size, height: size, borderRadius: r, backgroundColor: colors.navy100 }, style]}
      />
    )
  }
  return (
    <View style={[styles.fallback, { width: size, height: size, borderRadius: r }, style]}>
      <Text style={[styles.text, { fontSize: size * 0.36 }]}>{initials(firstName, lastName) || '?'}</Text>
    </View>
  )
}

const styles = StyleSheet.create({
  fallback: { backgroundColor: colors.navy800, alignItems: 'center', justifyContent: 'center' },
  text: { color: colors.teal400, fontWeight: weight.heavy },
})
