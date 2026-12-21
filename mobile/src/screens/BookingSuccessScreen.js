import { Ionicons } from '@expo/vector-icons'
import { useState } from 'react'
import { Alert, StyleSheet, Text, View } from 'react-native'
import { useSafeAreaInsets } from 'react-native-safe-area-context'
import Button from '../components/Button'
import StatusBadge from '../components/StatusBadge'
import { colors, font, radius, shadow, weight } from '../theme'
import { formatDate, formatMoney, formatTime } from '../utils/format'
import { openCheckout } from '../services/paymentService'
import useStatusBar from '../utils/useStatusBar'

/** Randevu oluşturulduktan sonra gösterilir; bilgiler backend'in döndürdüğü kayıttan gelir. */
export default function BookingSuccessScreen({ navigation, route }) {
  useStatusBar('dark')
  const { booking } = route.params
  const insets = useSafeAreaInsets()

  const needsDeposit = booking.payment?.status === 'DEPOSIT_PENDING'
  const [opening, setOpening] = useState(false)

  // Kapora iyzico'nun güvenli sayfasında ödenir; dönüşte "Randevularım" ekranı durumu yeniler.
  const payDeposit = async () => {
    setOpening(true)
    try {
      await openCheckout(booking.id, 'deposit')
      goToBookings()
    } catch (e) {
      Alert.alert('Ödeme sayfası açılamadı', e.message)
    } finally {
      setOpening(false)
    }
  }

  const goToBookings = () =>
    navigation.reset({ index: 0, routes: [{ name: 'Main', params: { screen: 'MyBookingsTab' } }] })

  return (
    <View style={[styles.wrap, { paddingTop: insets.top + 40, paddingBottom: insets.bottom + 20 }]}>
      <View style={styles.center}>
        <View style={styles.ring}>
          <View style={styles.circle}>
            <Ionicons name="checkmark" size={48} color="#fff" />
          </View>
        </View>
        <Text style={styles.title}>Randevunuz başarıyla oluşturuldu.</Text>
        <Text style={styles.text}>
          {needsDeposit
            ? `Talebinizin ustaya iletilmesi için ${formatMoney(booking.payment.depositAmount)} kaporayı ödeyin. Ödeme iyzico'nun güvenli sayfasında yapılır.`
            : 'Talebiniz ustaya iletildi. Usta onayladığında randevu durumunuz güncellenecek.'}
        </Text>

        <View style={styles.card}>
          <Row icon="person-outline" label="Usta" value={booking.provider?.fullName} />
          <Row icon="construct-outline" label="Hizmet" value={booking.category?.name} />
          <Row icon="calendar-outline" label="Tarih" value={`${formatDate(booking.scheduledAt)} · ${formatTime(booking.scheduledAt)}`} />
          <View style={styles.statusRow}>
            <Text style={styles.label}>Durum</Text>
            <StatusBadge status={booking.status} />
          </View>
        </View>
      </View>
      <View style={styles.actions}>
        {needsDeposit ? (
          <Button title={`Kaporayı öde (${formatMoney(booking.payment.depositAmount)})`} icon="card-outline" onPress={payDeposit} loading={opening} />
        ) : null}
        <Button
          title={needsDeposit ? 'Sonra öde, randevularıma git' : 'Randevularıma git'}
          icon="list-outline"
          variant={needsDeposit ? 'outline' : 'primary'}
          onPress={goToBookings}
          style={needsDeposit ? { marginTop: 8 } : undefined}
        />
        <Button
          title="Ana sayfaya dön"
          variant="ghost"
          onPress={() => navigation.reset({ index: 0, routes: [{ name: 'Main' }] })}
          style={{ marginTop: 6 }}
        />
      </View>
    </View>
  )
}

function Row({ icon, label, value }) {
  return (
    <View style={styles.row}>
      <Ionicons name={icon} size={17} color={colors.muted} />
      <Text style={styles.label}>{label}</Text>
      <Text style={styles.value} numberOfLines={1}>
        {value || '—'}
      </Text>
    </View>
  )
}

const styles = StyleSheet.create({
  wrap: { flex: 1, backgroundColor: colors.background, paddingHorizontal: 20, justifyContent: 'space-between' },
  center: { alignItems: 'center' },
  ring: { width: 120, height: 120, borderRadius: 60, backgroundColor: colors.teal100, alignItems: 'center', justifyContent: 'center' },
  circle: { width: 88, height: 88, borderRadius: 44, backgroundColor: colors.teal500, alignItems: 'center', justifyContent: 'center' },
  title: { fontSize: font.xxl, fontWeight: weight.heavy, color: colors.ink, textAlign: 'center', marginTop: 24 },
  text: { fontSize: font.md, color: colors.muted, textAlign: 'center', marginTop: 10, lineHeight: 22 },
  card: { alignSelf: 'stretch', backgroundColor: colors.surface, borderRadius: radius.lg, padding: 16, marginTop: 26, ...shadow.md },
  row: { flexDirection: 'row', alignItems: 'center', gap: 10, paddingVertical: 9 },
  statusRow: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', paddingTop: 9, paddingLeft: 27 },
  label: { fontSize: font.sm, color: colors.muted, width: 60 },
  value: { flex: 1, fontSize: font.md, color: colors.ink, fontWeight: weight.semibold, textAlign: 'right' },
  actions: { alignSelf: 'stretch' },
})
