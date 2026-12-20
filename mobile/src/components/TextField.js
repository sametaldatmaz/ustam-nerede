import { Ionicons } from '@expo/vector-icons'
import { forwardRef, useState } from 'react'
import { Pressable, StyleSheet, Text, TextInput, View } from 'react-native'
import { colors, font, radius, weight } from '../theme'

/** Etiketli giriş alanı; hata mesajı, ikon ve şifre göster/gizle desteği vardır. */
const TextField = forwardRef(function TextField(
  { label, error, icon, secure = false, multiline = false, hint, style, ...inputProps },
  ref,
) {
  const [focused, setFocused] = useState(false)
  const [hidden, setHidden] = useState(secure)
  const borderColor = error ? colors.danger : focused ? colors.teal500 : colors.line

  return (
    <View style={[styles.wrap, style]}>
      {label ? <Text style={styles.label}>{label}</Text> : null}
      <View style={[styles.box, { borderColor }, focused && styles.focused, multiline && styles.multiBox]}>
        {icon ? (
          <Ionicons
            name={icon}
            size={19}
            color={focused ? colors.teal600 : colors.subtle}
            style={multiline ? styles.multiIcon : null}
          />
        ) : null}
        <TextInput
          ref={ref}
          style={[styles.input, multiline && styles.multiInput]}
          placeholderTextColor={colors.subtle}
          secureTextEntry={hidden}
          multiline={multiline}
          textAlignVertical={multiline ? 'top' : 'center'}
          onFocus={() => setFocused(true)}
          onBlur={() => setFocused(false)}
          {...inputProps}
        />
        {secure ? (
          <Pressable
            onPress={() => setHidden((h) => !h)}
            hitSlop={10}
            accessibilityLabel={hidden ? 'Şifreyi göster' : 'Şifreyi gizle'}
          >
            <Ionicons name={hidden ? 'eye-outline' : 'eye-off-outline'} size={20} color={colors.muted} />
          </Pressable>
        ) : null}
      </View>
      {error ? (
        <Text style={styles.error}>{error}</Text>
      ) : hint ? (
        <Text style={styles.hint}>{hint}</Text>
      ) : null}
    </View>
  )
})

export default TextField

const styles = StyleSheet.create({
  wrap: { marginBottom: 14 },
  label: { fontSize: font.sm, fontWeight: weight.semibold, color: colors.text, marginBottom: 6 },
  box: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
    minHeight: 52,
    paddingHorizontal: 14,
    borderWidth: 1.5,
    borderRadius: radius.md,
    backgroundColor: colors.surface,
  },
  focused: { backgroundColor: '#fbfffe' },
  multiBox: { alignItems: 'flex-start', paddingVertical: 12 },
  multiIcon: { marginTop: 2 },
  input: { flex: 1, fontSize: font.md, color: colors.ink, paddingVertical: 10 },
  multiInput: { minHeight: 96, paddingVertical: 0 },
  error: { color: colors.danger, fontSize: font.xs, marginTop: 5, fontWeight: weight.medium },
  hint: { color: colors.muted, fontSize: font.xs, marginTop: 5 },
})
