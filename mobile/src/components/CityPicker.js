import { Ionicons } from '@expo/vector-icons'
import { useMemo, useState } from 'react'
import { FlatList, Modal, Pressable, StyleSheet, Text, TextInput, View } from 'react-native'
import { useSafeAreaInsets } from 'react-native-safe-area-context'
import { CITIES } from '../data/turkeyCities'
import { colors, font, radius, weight } from '../theme'
import { normalizeText } from '../utils/text'

/** İl seçimi: dokununca aranabilir 81 il listesi açılır. */
export default function CityPicker({ label = 'İl', value, onChange, error }) {
  const [open, setOpen] = useState(false)
  const [query, setQuery] = useState('')
  const insets = useSafeAreaInsets()

  const list = useMemo(() => {
    const q = normalizeText(query)
    return q ? CITIES.filter((c) => normalizeText(c).includes(q)) : CITIES
  }, [query])

  const pick = (city) => {
    onChange(city)
    setOpen(false)
    setQuery('')
  }

  return (
    <View style={styles.wrap}>
      <Text style={styles.label}>{label}</Text>
      <Pressable style={[styles.field, error && { borderColor: colors.danger }]} onPress={() => setOpen(true)}>
        <Ionicons name="map-outline" size={19} color={colors.subtle} />
        <Text style={[styles.value, !value && { color: colors.subtle }]}>{value || 'İl seçin'}</Text>
        <Ionicons name="chevron-down" size={18} color={colors.muted} />
      </Pressable>
      {error ? <Text style={styles.error}>{error}</Text> : null}

      <Modal visible={open} animationType="slide" onRequestClose={() => setOpen(false)}>
        <View style={[styles.modal, { paddingTop: insets.top + 8 }]}>
          <View style={styles.modalHead}>
            <Text style={styles.modalTitle}>İl seçin</Text>
            <Pressable onPress={() => setOpen(false)} hitSlop={10} accessibilityLabel="Kapat">
              <Ionicons name="close" size={26} color={colors.ink} />
            </Pressable>
          </View>
          <View style={styles.search}>
            <Ionicons name="search" size={18} color={colors.muted} />
            <TextInput
              style={styles.searchInput}
              value={query}
              onChangeText={setQuery}
              placeholder="İl ara"
              placeholderTextColor={colors.subtle}
              autoFocus
            />
          </View>
          <FlatList
            data={list}
            keyExtractor={(c) => c}
            keyboardShouldPersistTaps="handled"
            contentContainerStyle={{ paddingBottom: insets.bottom + 20 }}
            renderItem={({ item }) => (
              <Pressable style={styles.item} onPress={() => pick(item)}>
                <Text style={[styles.itemText, item === value && styles.itemActive]}>{item}</Text>
                {item === value ? <Ionicons name="checkmark" size={20} color={colors.teal600} /> : null}
              </Pressable>
            )}
            ListEmptyComponent={<Text style={styles.empty}>Eşleşen il bulunamadı.</Text>}
          />
        </View>
      </Modal>
    </View>
  )
}

const styles = StyleSheet.create({
  wrap: { marginBottom: 14 },
  label: { fontSize: font.sm, fontWeight: weight.semibold, color: colors.text, marginBottom: 6 },
  field: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
    height: 52,
    paddingHorizontal: 14,
    borderWidth: 1.5,
    borderColor: colors.line,
    borderRadius: radius.md,
    backgroundColor: colors.surface,
  },
  value: { flex: 1, fontSize: font.md, color: colors.ink },
  error: { color: colors.danger, fontSize: font.xs, marginTop: 5 },
  modal: { flex: 1, backgroundColor: colors.surface },
  modalHead: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', paddingHorizontal: 20, paddingVertical: 10 },
  modalTitle: { fontSize: font.xl, fontWeight: weight.heavy, color: colors.ink },
  search: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
    marginHorizontal: 16,
    marginBottom: 8,
    height: 48,
    paddingHorizontal: 14,
    borderRadius: radius.md,
    backgroundColor: colors.background,
  },
  searchInput: { flex: 1, fontSize: font.md, color: colors.ink },
  item: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingHorizontal: 20,
    paddingVertical: 15,
    borderBottomWidth: 1,
    borderBottomColor: colors.line,
  },
  itemText: { fontSize: font.md, color: colors.text },
  itemActive: { color: colors.teal600, fontWeight: weight.bold },
  empty: { textAlign: 'center', color: colors.muted, marginTop: 24 },
})
