import { Ionicons } from '@expo/vector-icons'
import { StyleSheet, Text, View } from 'react-native'
import { colors, font, radius, weight } from '../theme'
import { formatDate, formatMoney, formatTime, PAYMENT_STATUS } from '../utils/format'

/** Randevunun ödeme özeti: kapora, ustanın ücret kalemleri, kalan tutar ve durum. */
export default function PaymentInfo({ payment }) {
  if (!payment || payment.status === 'NOT_REQUIRED') return null
  const s = PAYMENT_STATUS[payment.status] ?? { label: payment.status, color: colors.muted, bg: colors.background }
  const hasItems = payment.items?.length > 0

  return (
    <View style={styles.box}>
      <View style={styles.head}>
        <Ionicons name="card-outline" size={16} color={colors.navy700} />
        <Text style={styles.title}>Ödeme</Text>
        <View style={[styles.badge, { backgroundColor: s.bg }]}>
          <Text style={[styles.badgeText, { color: s.color }]}>{s.label}</Text>
        </View>
      </View>

      {hasItems ? (
        <>
          {payment.items.map((item, i) => (
            <Line key={i} label={item.description} value={formatMoney(item.amount)} />
          ))}
          <View style={styles.divider} />
          <Line label="Toplam" value={formatMoney(payment.totalAmount)} bold />
          <Line label="Ödenen kapora" value={`−${formatMoney(payment.depositAmount)}`} muted />
          <Line label={payment.status === 'PAID' ? 'Tahsil edilen' : 'Kalan tutar'} value={formatMoney(payment.remainingAmount)} bold />
        </>
      ) : (
        <Line label="Kapora" value={formatMoney(payment.depositAmount)} />
      )}

      {payment.status === 'DEPOSIT_PENDING' ? (
        <Text style={styles.hint}>Talebinizin ustaya iletilmesi için kaporayı ödeyin.</Text>
      ) : null}
      {payment.status === 'AWAITING_APPROVAL' && payment.chargeDueAt ? (
        <Text style={styles.notice}>
          {formatDate(payment.chargeDueAt)} {formatTime(payment.chargeDueAt)} tarihine kadar onaylamaz veya itiraz etmezseniz kalan tutar
          kayıtlı kartınızdan otomatik çekilir.
        </Text>
      ) : null}
      {payment.note ? <Text style={styles.note}>{payment.note}</Text> : null}
    </View>
  )
}

function Line({ label, value, bold, muted }) {
  return (
    <View style={styles.line}>
      <Text style={[styles.lineLabel, bold && styles.bold, muted && styles.muted]} numberOfLines={2}>
        {label}
      </Text>
      <Text style={[styles.lineValue, bold && styles.bold, muted && styles.muted]}>{value}</Text>
    </View>
  )
}

const styles = StyleSheet.create({
  box: { marginTop: 12, padding: 12, borderRadius: radius.sm, backgroundColor: colors.background, gap: 4 },
  head: { flexDirection: 'row', alignItems: 'center', gap: 6, marginBottom: 6 },
  title: { flex: 1, fontSize: font.sm, fontWeight: weight.heavy, color: colors.ink },
  badge: { paddingHorizontal: 10, paddingVertical: 4, borderRadius: radius.pill },
  badgeText: { fontSize: font.xs, fontWeight: weight.heavy },
  line: { flexDirection: 'row', justifyContent: 'space-between', gap: 12 },
  lineLabel: { flex: 1, fontSize: font.sm, color: colors.text },
  lineValue: { fontSize: font.sm, color: colors.text, fontVariant: ['tabular-nums'] },
  bold: { fontWeight: weight.heavy, color: colors.ink },
  muted: { color: colors.muted },
  divider: { height: 1, backgroundColor: colors.line, marginVertical: 4 },
  hint: { fontSize: font.xs, color: colors.muted, marginTop: 4 },
  notice: { fontSize: font.xs, color: colors.warning, fontWeight: weight.semibold, marginTop: 6 },
  note: { fontSize: font.xs, color: colors.muted, fontStyle: 'italic', marginTop: 4 },
})
