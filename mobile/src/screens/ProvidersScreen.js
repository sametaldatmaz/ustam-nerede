import { useCallback, useEffect, useState } from 'react'
import { ActivityIndicator, FlatList, RefreshControl, StyleSheet, Text, View } from 'react-native'
import ProviderCard from '../components/ProviderCard'
import { EmptyState, ErrorState, LoadingState } from '../components/StateView'
import { fetchProviders } from '../services/providerService'
import { colors, font, weight } from '../theme'
import useStatusBar from '../utils/useStatusBar'

const PAGE_SIZE = 12

/** Kategoriye göre usta listesi (sayfalı, sonsuz kaydırma). categoryId yoksa tüm onaylı ustalar. */
export default function ProvidersScreen({ navigation, route }) {
  useStatusBar('dark')
  const { categoryId, categoryName } = route.params ?? {}
  const [items, setItems] = useState([])
  const [page, setPage] = useState({ number: 0, totalPages: 0, totalElements: 0 })
  const [status, setStatus] = useState('loading') // loading | ready | error | refreshing | more
  const [error, setError] = useState(null)

  useEffect(() => {
    navigation.setOptions({ title: categoryName || 'Tüm ustalar' })
  }, [navigation, categoryName])

  const load = useCallback(
    async (pageNumber, mode) => {
      setStatus(mode)
      setError(null)
      try {
        const data = await fetchProviders({ categoryId, page: pageNumber, size: PAGE_SIZE })
        setItems((prev) => (pageNumber === 0 ? data.content : [...prev, ...data.content]))
        setPage({ number: data.page, totalPages: data.totalPages, totalElements: data.totalElements })
        setStatus('ready')
      } catch (e) {
        setError(e)
        setStatus(pageNumber === 0 ? 'error' : 'ready')
      }
    },
    [categoryId],
  )

  useEffect(() => {
    load(0, 'loading')
  }, [load])

  const loadMore = () => {
    if (status === 'ready' && page.number + 1 < page.totalPages) load(page.number + 1, 'more')
  }

  if (status === 'loading') return <LoadingState message="Ustalar yükleniyor..." />
  if (status === 'error') return <ErrorState message={error?.message} onRetry={() => load(0, 'loading')} />

  return (
    <FlatList
      style={styles.flex}
      data={items}
      keyExtractor={(p) => String(p.id)}
      contentContainerStyle={styles.list}
      onEndReached={loadMore}
      onEndReachedThreshold={0.4}
      refreshControl={
        <RefreshControl refreshing={status === 'refreshing'} onRefresh={() => load(0, 'refreshing')} tintColor={colors.teal500} />
      }
      ListHeaderComponent={
        items.length ? (
          <Text style={styles.count}>
            <Text style={styles.countStrong}>{page.totalElements}</Text> usta bulundu
          </Text>
        ) : null
      }
      renderItem={({ item }) => (
        <ProviderCard provider={item} onPress={() => navigation.navigate('ProviderDetail', { providerId: item.id })} />
      )}
      ListFooterComponent={
        status === 'more' ? (
          <ActivityIndicator color={colors.teal500} style={{ marginVertical: 16 }} />
        ) : error ? (
          <Text style={styles.footerError}>{error.message}</Text>
        ) : null
      }
      ListEmptyComponent={
        <EmptyState
          icon="people-outline"
          title="Henüz kayıt bulunmuyor."
          message={
            categoryName
              ? `${categoryName} kategorisinde şu an onaylı usta bulunmuyor. Daha sonra tekrar kontrol edin.`
              : 'Şu an onaylı usta bulunmuyor.'
          }
        />
      }
    />
  )
}

const styles = StyleSheet.create({
  flex: { flex: 1, backgroundColor: colors.background },
  list: { padding: 16, paddingBottom: 32, flexGrow: 1 },
  count: { fontSize: font.sm, color: colors.muted, marginBottom: 12 },
  countStrong: { fontWeight: weight.bold, color: colors.ink },
  footerError: { color: colors.danger, textAlign: 'center', fontSize: font.sm, marginVertical: 12 },
})
