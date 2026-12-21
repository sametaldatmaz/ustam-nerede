import { useFocusEffect } from '@react-navigation/native'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { Alert, AppState, FlatList, Pressable, RefreshControl, ScrollView, StyleSheet, Text, View } from 'react-native'
import BookingCard from '../components/BookingCard'
import Button from '../components/Button'
import ScreenHeader from '../components/ScreenHeader'
import { EmptyState, ErrorState, LoadingState } from '../components/StateView'
import { useAuth } from '../context/AuthContext'
import { cancelBooking, fetchMyBookings } from '../services/bookingService'
import { approvePrice, disputePrice, openCheckout } from '../services/paymentService'
import { colors, font, radius, weight } from '../theme'
import confirmAction from '../utils/confirm'
import { BOOKING_STATUS, formatMoney } from '../utils/format'
import useAsync from '../utils/useAsync'
import useStatusBar from '../utils/useStatusBar'

const FILTERS = [{ key: 'ALL', label: 'Tümü' }, ...Object.entries(BOOKING_STATUS).map(([key, s]) => ({ key, label: s.label }))]

export default function MyBookingsScreen({ navigation }) {
  useStatusBar('dark')
  const { isCustomer } = useAuth()
  if (!isCustomer) {
    return (
      <View style={styles.flex}>
        <ScreenHeader title="Randevularım" />
        <EmptyState
          icon="briefcase-outline"
          title="Bu ekran müşteri hesapları içindir"
          message="Usta hesabınıza gelen randevu taleplerini web sitesindeki usta panelinden yönetebilirsiniz."
        />
      </View>
    )
  }
  return <CustomerBookings navigation={navigation} />
}

function CustomerBookings({ navigation }) {
  const { data, loading, error, refreshing, reload, refresh, silentReload } = useAsync(() => fetchMyBookings({ size: 50 }))
  const [filter, setFilter] = useState('ALL')
  const [cancellingId, setCancellingId] = useState(null)
  const [paymentBusyId, setPaymentBusyId] = useState(null)
  const firstFocus = useRef(true)

  // iyzico ödemesi telefonun tarayıcısında yapılır; uygulamaya dönülünce ödeme durumu yenilenir.
  useEffect(() => {
    const sub = AppState.addEventListener('change', (state) => {
      if (state === 'active') silentReload()
    })
    return () => sub.remove()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const runPayment = async (booking, action) => {
    setPaymentBusyId(booking.id)
    try {
      return await action()
    } catch (e) {
      Alert.alert('İşlem yapılamadı', e.message)
      return null
    } finally {
      setPaymentBusyId(null)
    }
  }

  const pay = (booking, type) => runPayment(booking, () => openCheckout(booking.id, type))

  const approve = (booking) => {
    confirmAction({
      title: 'Ücreti onayla',
      message: `Ustanın girdiği ücreti onaylıyor musunuz? Kalan ${formatMoney(booking.payment.remainingAmount)} kayıtlı kartınızdan çekilecek.`,
      confirmText: 'Onayla ve öde',
      onConfirm: async () => {
        const updated = await runPayment(booking, () => approvePrice(booking.id))
        if (!updated) return
        if (updated.payment?.status === 'PAID') Alert.alert('Ödeme alındı', 'Teşekkürler! Ustanızı değerlendirmeyi unutmayın.')
        else Alert.alert('Ödeme alınamadı', updated.payment?.note ?? 'Kalan tutarı kartınızla ödeyebilirsiniz.')
        await silentReload()
      },
    })
  }

  const dispute = async (booking, reason, done) => {
    if (reason.length < 5) {
      Alert.alert('İtiraz sebebi', 'Lütfen itiraz sebebinizi en az 5 karakterle yazın.')
      return
    }
    const updated = await runPayment(booking, () => disputePrice(booking.id, reason))
    if (!updated) return
    done()
    Alert.alert('İtirazınız alındı', 'Otomatik çekim durduruldu. Yönetici inceleyip sizinle iletişime geçecek.')
    await silentReload()
  }

  // Değerlendirme veya yeni randevu sonrası sekmeye dönüldüğünde liste yenilenir.
  useFocusEffect(
    useCallback(() => {
      if (firstFocus.current) {
        firstFocus.current = false
        return
      }
      silentReload()
      // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []),
  )

  const items = useMemo(() => {
    const all = data?.content ?? []
    return filter === 'ALL' ? all : all.filter((b) => b.status === filter)
  }, [data, filter])

  const confirmCancel = (booking) => {
    confirmAction({
      title: 'Randevuyu iptal et',
      message: 'Bu randevuyu iptal etmek istediğinize emin misiniz? Bu işlem geri alınamaz.',
      confirmText: 'İptal et',
      cancelText: 'Vazgeç',
      destructive: true,
      onConfirm: async () => {
        setCancellingId(booking.id)
        try {
          await cancelBooking(booking.id)
          await silentReload()
        } catch (e) {
          Alert.alert('İptal edilemedi', e.message)
        } finally {
          setCancellingId(null)
        }
      },
    })
  }

  return (
    <View style={styles.flex}>
      <ScreenHeader title="Randevularım" subtitle={data ? `${data.totalElements} randevu` : undefined} />
      <View>
        <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={styles.filters}>
          {FILTERS.map((f) => (
            <Pressable key={f.key} onPress={() => setFilter(f.key)} style={[styles.filter, filter === f.key && styles.filterActive]}>
              <Text style={[styles.filterText, filter === f.key && styles.filterTextActive]}>{f.label}</Text>
            </Pressable>
          ))}
        </ScrollView>
      </View>
      {loading ? (
        <LoadingState message="Randevularınız yükleniyor..." />
      ) : error ? (
        <ErrorState message={error.message} onRetry={reload} />
      ) : (
        <FlatList
          data={items}
          keyExtractor={(b) => String(b.id)}
          contentContainerStyle={styles.list}
          refreshControl={<RefreshControl refreshing={refreshing} onRefresh={refresh} tintColor={colors.teal500} />}
          renderItem={({ item }) => (
            <BookingCard
              booking={item}
              cancelling={cancellingId === item.id}
              paymentBusy={paymentBusyId === item.id}
              onPay={(type) => pay(item, type)}
              onApprove={() => approve(item)}
              onDispute={(reason, done) => dispute(item, reason, done)}
              onCancel={() => confirmCancel(item)}
              onReview={() => navigation.navigate('Review', { booking: item })}
              onOpenProvider={() => navigation.navigate('ProviderDetail', { providerId: item.provider.id })}
            />
          )}
          ListEmptyComponent={
            <EmptyState
              icon="calendar-outline"
              title="Henüz kayıt bulunmuyor."
              message={
                filter === 'ALL'
                  ? 'Oluşturduğunuz randevular burada listelenecek.'
                  : `"${FILTERS.find((f) => f.key === filter)?.label}" durumunda randevunuz yok.`
              }
              action={
                filter === 'ALL' ? (
                  <Button title="Usta bul" icon="search" size="md" onPress={() => navigation.navigate('CategoriesTab')} />
                ) : null
              }
            />
          }
        />
      )}
    </View>
  )
}

const styles = StyleSheet.create({
  flex: { flex: 1, backgroundColor: colors.background },
  filters: { paddingHorizontal: 16, gap: 8, paddingBottom: 8 },
  filter: {
    paddingHorizontal: 14,
    paddingVertical: 8,
    borderRadius: radius.pill,
    backgroundColor: colors.surface,
    borderWidth: 1,
    borderColor: colors.line,
  },
  filterActive: { backgroundColor: colors.navy900, borderColor: colors.navy900 },
  filterText: { fontSize: font.sm, color: colors.text, fontWeight: weight.semibold },
  filterTextActive: { color: '#fff' },
  list: { padding: 16, paddingTop: 8, paddingBottom: 32, flexGrow: 1 },
})
