import { Ionicons, MaterialCommunityIcons } from '@expo/vector-icons'
import { Pressable, StyleSheet, Text, View } from 'react-native'
import { getCategoryVisual } from '../data/categoryVisuals'
import { colors, font, radius, shadow, weight } from '../theme'
import { formatDate, formatMoney, formatTime, isFuture } from '../utils/format'
import Avatar from './Avatar'
import Button from './Button'
import PaymentInfo from './PaymentInfo'
import TextField from './TextField'
import { useState } from 'react'
import StatusBadge from './StatusBadge'

/** Müşterinin randevu kartı: usta, kategori, tarih, saat, adres, açıklama, durum ve işlemler. */
export default function BookingCard({ booking, onReview, onCancel, onOpenProvider, cancelling, onPay, onApprove, onDispute, paymentBusy }) {
  const b = booking
  const v = getCategoryVisual(b.category?.name)
  const [firstName, ...rest] = (b.provider?.fullName ?? '').split(' ')
  const address = [b.address?.addressLine, b.address?.district, b.address?.city].filter(Boolean).join(', ')
  const canCancel = (b.status === 'PENDING' || b.status === 'CONFIRMED') && isFuture(b.scheduledAt)
  const canReview = b.status === 'COMPLETED' && !b.reviewed
  const pay = b.payment?.status
  const needsDeposit = pay === 'DEPOSIT_PENDING' && (b.status === 'PENDING' || b.status === 'CONFIRMED')
  const [disputing, setDisputing] = useState(false)
  const [reason, setReason] = useState('')

  return (
    <View style={styles.card}>
      <View style={styles.head}>
        <View style={[styles.catIcon, { backgroundColor: `${v.tint}1f` }]}>
          <MaterialCommunityIcons name={v.icon} size={18} color={v.tint} />
        </View>
        <Text style={styles.category} numberOfLines={1}>
          {b.category?.name}
        </Text>
        <StatusBadge status={b.status} />
      </View>

      <Pressable style={styles.provider} onPress={onOpenProvider} disabled={!onOpenProvider}>
        <Avatar uri={b.provider?.photoUrl} firstName={firstName} lastName={rest.join(' ')} size={46} />
        <View style={{ flex: 1 }}>
          <Text style={styles.providerName}>{b.provider?.fullName}</Text>
          {b.provider?.headline ? <Text style={styles.providerHeadline}>{b.provider.headline}</Text> : null}
        </View>
        {b.provider?.phone ? (
          <View style={styles.phone}>
            <Ionicons name="call" size={13} color={colors.teal600} />
            <Text style={styles.phoneText}>{b.provider.phone}</Text>
          </View>
        ) : null}
      </Pressable>

      <View style={styles.when}>
        <View style={styles.whenItem}>
          <Ionicons name="calendar-outline" size={16} color={colors.navy700} />
          <Text style={styles.whenText}>{formatDate(b.scheduledAt)}</Text>
        </View>
        <View style={styles.whenItem}>
          <Ionicons name="time-outline" size={16} color={colors.navy700} />
          <Text style={styles.whenText}>{formatTime(b.scheduledAt)}</Text>
        </View>
      </View>

      {address ? <Info icon="location-outline" text={address} /> : null}
      {b.description ? <Info icon="document-text-outline" text={b.description} /> : null}
      {b.cancelReason ? (
        <Info icon="chatbox-ellipses-outline" text={`${b.status === 'REJECTED' ? 'Ret' : 'İptal'} nedeni: ${b.cancelReason}`} />
      ) : null}

      <PaymentInfo payment={b.payment} />
      {needsDeposit && onPay ? (
        <Button
          title={`Kaporayı öde (${formatMoney(b.payment.depositAmount)})`}
          icon="card-outline"
          size="md"
          onPress={() => onPay('deposit')}
          loading={paymentBusy}
          style={styles.payButton}
        />
      ) : null}
      {pay === 'CHARGE_FAILED' && onPay ? (
        <Button
          title={`Kalan tutarı öde (${formatMoney(b.payment.remainingAmount)})`}
          icon="card-outline"
          size="md"
          onPress={() => onPay('remaining')}
          loading={paymentBusy}
          style={styles.payButton}
        />
      ) : null}
      {pay === 'AWAITING_APPROVAL' && onApprove ? (
        disputing ? (
          <View style={styles.dispute}>
            <TextField
              label="İtiraz sebebi"
              value={reason}
              onChangeText={setReason}
              multiline
              maxLength={500}
              placeholder="Örn. Telefonda 500 TL denmişti."
            />
            <View style={styles.actions}>
              <Button
                title="İtirazı gönder"
                size="md"
                loading={paymentBusy}
                onPress={() => onDispute(reason.trim(), () => setDisputing(false))}
                style={{ flex: 1 }}
              />
              <Button title="Vazgeç" variant="ghost" size="md" onPress={() => setDisputing(false)} style={{ flex: 1 }} />
            </View>
          </View>
        ) : (
          <View style={styles.actions}>
            <Button
              title={`Onayla · ${formatMoney(b.payment.remainingAmount)}`}
              icon="checkmark-circle-outline"
              size="md"
              onPress={onApprove}
              loading={paymentBusy}
              style={{ flex: 1 }}
            />
            <Button title="İtiraz et" icon="alert-circle-outline" variant="outline" size="md" onPress={() => setDisputing(true)} style={{ flex: 1 }} />
          </View>
        )
      ) : null}
      {b.status === 'COMPLETED' && b.reviewed ? (
        <View style={styles.reviewed}>
          <Ionicons name="star" size={14} color={colors.star} />
          <Text style={styles.reviewedText}>Bu randevuyu değerlendirdiniz. Teşekkürler!</Text>
        </View>
      ) : null}

      {canReview || canCancel ? (
        <View style={styles.actions}>
          {canReview ? <Button title="Değerlendir" icon="star-outline" size="md" onPress={onReview} style={{ flex: 1 }} /> : null}
          {canCancel ? (
            <Button
              title="Randevuyu iptal et"
              icon="close-circle-outline"
              variant="danger"
              size="md"
              onPress={onCancel}
              loading={cancelling}
              style={{ flex: 1 }}
            />
          ) : null}
        </View>
      ) : null}
    </View>
  )
}

function Info({ icon, text }) {
  return (
    <View style={styles.info}>
      <Ionicons name={icon} size={15} color={colors.muted} style={{ marginTop: 2 }} />
      <Text style={styles.infoText}>{text}</Text>
    </View>
  )
}

const styles = StyleSheet.create({
  payButton: { marginTop: 12 },
  dispute: { marginTop: 12 },
  card: { backgroundColor: colors.surface, borderRadius: radius.lg, padding: 16, marginBottom: 14, ...shadow.md },
  head: { flexDirection: 'row', alignItems: 'center', gap: 8 },
  catIcon: { width: 32, height: 32, borderRadius: 10, alignItems: 'center', justifyContent: 'center' },
  category: { flex: 1, fontSize: font.md, fontWeight: weight.bold, color: colors.ink },
  provider: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    marginTop: 14,
    paddingTop: 14,
    borderTopWidth: 1,
    borderTopColor: colors.line,
  },
  providerName: { fontSize: font.md, fontWeight: weight.bold, color: colors.ink },
  providerHeadline: { fontSize: font.xs, color: colors.muted, marginTop: 2 },
  phone: { flexDirection: 'row', alignItems: 'center', gap: 4, backgroundColor: colors.teal50, paddingHorizontal: 8, paddingVertical: 5, borderRadius: radius.pill },
  phoneText: { fontSize: font.xs, color: colors.teal600, fontWeight: weight.bold },
  when: {
    flexDirection: 'row',
    gap: 10,
    marginTop: 14,
    backgroundColor: colors.background,
    padding: 10,
    borderRadius: radius.sm,
  },
  whenItem: { flexDirection: 'row', alignItems: 'center', gap: 6, flex: 1 },
  whenText: { fontSize: font.sm, fontWeight: weight.bold, color: colors.navy800 },
  info: { flexDirection: 'row', gap: 8, marginTop: 10 },
  infoText: { flex: 1, fontSize: font.sm, color: colors.text, lineHeight: 19 },
  reviewed: { flexDirection: 'row', alignItems: 'center', gap: 8, marginTop: 12, padding: 10, borderRadius: radius.sm, backgroundColor: colors.warningSoft },
  reviewedText: { fontSize: font.xs, color: colors.warning, fontWeight: weight.semibold, flex: 1 },
  actions: { flexDirection: 'row', gap: 10, marginTop: 14 },
})
