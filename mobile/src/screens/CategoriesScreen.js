import { Ionicons } from '@expo/vector-icons'
import { useMemo, useState } from 'react'
import { FlatList, RefreshControl, StyleSheet, TextInput, View } from 'react-native'
import { CategoryRow } from '../components/CategoryTile'
import ScreenHeader from '../components/ScreenHeader'
import { EmptyState, ErrorState, LoadingState } from '../components/StateView'
import { fetchCategories } from '../services/categoryService'
import { colors, font, radius, shadow } from '../theme'
import { normalizeText } from '../utils/text'
import useAsync from '../utils/useAsync'
import useStatusBar from '../utils/useStatusBar'

export default function CategoriesScreen({ navigation }) {
  useStatusBar('dark')
  const { data, loading, error, refreshing, reload, refresh } = useAsync(fetchCategories)
  const [query, setQuery] = useState('')

  const filtered = useMemo(() => {
    const q = normalizeText(query)
    if (!q) return data ?? []
    return (data ?? []).filter((c) => normalizeText(`${c.name} ${c.description ?? ''}`).includes(q))
  }, [data, query])

  return (
    <View style={styles.flex}>
      <ScreenHeader title="Kategoriler" subtitle="İhtiyacınız olan hizmeti seçin" />
      <View style={styles.searchWrap}>
        <View style={styles.search}>
          <Ionicons name="search" size={18} color={colors.muted} />
          <TextInput
            style={styles.input}
            value={query}
            onChangeText={setQuery}
            placeholder="Kategori ara (ör. elektrik)"
            placeholderTextColor={colors.subtle}
            returnKeyType="search"
          />
          {query ? <Ionicons name="close-circle" size={18} color={colors.subtle} onPress={() => setQuery('')} /> : null}
        </View>
      </View>
      {loading ? (
        <LoadingState message="Kategoriler yükleniyor..." />
      ) : error ? (
        <ErrorState message={error.message} onRetry={reload} />
      ) : (
        <FlatList
          data={filtered}
          keyExtractor={(c) => String(c.id)}
          contentContainerStyle={styles.list}
          refreshControl={<RefreshControl refreshing={refreshing} onRefresh={refresh} tintColor={colors.teal500} />}
          renderItem={({ item }) => (
            <CategoryRow
              category={item}
              onPress={() => navigation.navigate('Providers', { categoryId: item.id, categoryName: item.name })}
            />
          )}
          ListEmptyComponent={
            <EmptyState
              icon="grid-outline"
              title={query ? 'Sonuç bulunamadı' : 'Henüz kayıt bulunmuyor.'}
              message={query ? 'Farklı bir kelimeyle aramayı deneyin.' : 'Kategoriler eklendiğinde burada görünecek.'}
            />
          }
        />
      )}
    </View>
  )
}

const styles = StyleSheet.create({
  flex: { flex: 1, backgroundColor: colors.background },
  searchWrap: { paddingHorizontal: 16, paddingBottom: 8 },
  search: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
    height: 50,
    paddingHorizontal: 14,
    backgroundColor: colors.surface,
    borderRadius: radius.md,
    ...shadow.sm,
  },
  input: { flex: 1, fontSize: font.md, color: colors.ink },
  list: { padding: 16, paddingTop: 8, paddingBottom: 32 },
})
