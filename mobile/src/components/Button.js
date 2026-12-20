import { Ionicons } from '@expo/vector-icons'
import { ActivityIndicator, Pressable, StyleSheet, Text, View } from 'react-native'
import { colors, font, radius, shadow, weight } from '../theme'

const VARIANTS = {
  primary: { bg: colors.teal500, fg: '#fff', border: colors.teal500 },
  dark: { bg: colors.navy900, fg: '#fff', border: colors.navy900 },
  outline: { bg: colors.surface, fg: colors.navy900, border: colors.line },
  ghost: { bg: 'transparent', fg: colors.teal600, border: 'transparent' },
  danger: { bg: colors.dangerSoft, fg: colors.danger, border: colors.dangerSoft },
}

export default function Button({
  title,
  onPress,
  variant = 'primary',
  icon,
  iconRight,
  loading = false,
  disabled = false,
  size = 'lg',
  style,
}) {
  const v = VARIANTS[variant]
  const inactive = disabled || loading
  const height = size === 'sm' ? 38 : size === 'md' ? 46 : 54
  return (
    <Pressable
      onPress={onPress}
      disabled={inactive}
      accessibilityRole="button"
      accessibilityState={{ disabled: inactive, busy: loading }}
      style={({ pressed }) => [
        styles.base,
        { height, backgroundColor: v.bg, borderColor: v.border },
        variant === 'primary' && !inactive && shadow.sm,
        pressed && !inactive && styles.pressed,
        inactive && styles.disabled,
        style,
      ]}
    >
      {loading ? (
        <ActivityIndicator color={v.fg} />
      ) : (
        <View style={styles.row}>
          {icon ? <Ionicons name={icon} size={size === 'sm' ? 16 : 19} color={v.fg} /> : null}
          <Text style={[styles.label, { color: v.fg, fontSize: size === 'sm' ? font.sm : font.md }]}>{title}</Text>
          {iconRight ? <Ionicons name={iconRight} size={size === 'sm' ? 16 : 19} color={v.fg} /> : null}
        </View>
      )}
    </Pressable>
  )
}

const styles = StyleSheet.create({
  base: {
    borderRadius: radius.md,
    borderWidth: 1,
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: 18,
  },
  row: { flexDirection: 'row', alignItems: 'center', gap: 8 },
  label: { fontWeight: weight.bold, letterSpacing: 0.1 },
  pressed: { opacity: 0.85, transform: [{ scale: 0.985 }] },
  disabled: { opacity: 0.55 },
})
