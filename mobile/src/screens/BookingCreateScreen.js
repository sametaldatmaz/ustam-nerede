import { Ionicons, MaterialCommunityIcons } from '@expo/vector-icons'
import { useEffect, useMemo, useState } from 'react'
import { KeyboardAvoidingView, Platform, Pressable, ScrollView, StyleSheet, Text, View } from 'react-native'
import { useSafeAreaInsets } from 'react-native-safe-area-context'
import InlineAlert from '../components/Alert'
import Avatar from '../components/Avatar'
import Button from '../components/Button'
import CityPicker from '../components/CityPicker'
import TextField from '../components/TextField'
import { getCategoryVisual } from '../data/categoryVisuals'
import { DISTRICTS } from '../data/turkeyCities'
import { createBooking } from '../services/bookingService'
import { fetchPaymentConfig } from '../services/paymentService'
import { colors, font, radius, shadow, weight } from '../theme'
import { dayChip, formatMoney, longDay, toLocalDateTime } from '../utils/format'
import { fullName } from '../utils/text'
import useStatusBar from '../utils/useStatusBar'

// Seçilebilir günler ve saatler. Backend en fazla 180 gün sonrasını kabul eder;
// mobilde ilk 30 gün gösterilir. Çakışma ve geçmiş saat kontrolü backend'de yapılır.
const DAY_COUNT = 30
const HOURS = [8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20]

function buildDays() {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return Array.from({ length: DAY_COUNT }, (_, i) => {
    const d = new Date(today)
    d.setDate(today.getDate() + i)
    return d
  })
}

const pad = (n) => String(n).padStart(2, '0')

export default function BookingCreateScreen({ navigation, route }) {
  useStatusBar('dark')
  const { provider } = route.params
  const insets = useSafeAreaInsets()
  const days = useMemo(buildDays, [])

  const [categoryId, setCategoryId] = useState(provider.categories?.length === 1 ? provider.categories[0].id : null)
  const [dayIndex, setDayIndex] = useState(null)
  const [hour, setHour] = useState(null)
  const [city, setCity] = useState(provider.city ?? '')
  const [district, setDistrict] = useState('')
  const [addressLine, setAddressLine] = useState('')
  const [description, setDescription] = useState('')
  const [errors, setErrors] = useState({})
  const [serverError, setServerError] = useState(null)
  const [submitting, setSubmitting] = useState(false)
  const [payment, setPayment] = useState({ enabled: false })
  const [termsAccepted, setTermsAccepted] = useState(false)

  useEffect(() => {
    fetchPaymentConfig().then(setPayment)
  }, [])

  const selectedDay = dayIndex != null ? days[dayIndex] : null
  const isPastHour = (h) => {
    if (!selectedDay) return false
    const at = new Date(selectedDay)
    at.setHours(h, 0, 0, 0)
    return at.getTime() <= Date.now()
  }
  const districtSuggestions = DISTRICTS[city] ?? []

  const clearError = (key) => errors[key] && setErrors((e) => ({ ...e, [key]: undefined }))

  const validate = () => {
    const e = {}
    if (!categoryId) e.categoryId = 'Hizmet kategorisini seçin.'
    if (!selectedDay || hour == null) e.scheduledAt = 'Tarih ve saat seçin.'
    else if (isPastHour(hour)) e.scheduledAt = 'Geçmiş bir saat seçilemez.'
    if (!city) e.city = 'İl seçin.'
    if (!district.trim()) e.district = 'İlçe girin.'
    if (!addressLine.trim()) e.addressLine = 'Açık adresi girin.'
    if (!description.trim()) e.description = 'Yapılacak işi kısaca anlatın.'
    if (payment.enabled && !termsAccepted) e.paymentTermsAccepted = 'Devam etmek için ödeme koşullarını kabul edin.'
    return e
  }

  const submit = async () => {
    const found = validate()
    setErrors(found)
    setServerError(null)
    if (Object.keys(found).length) {
      setServerError('Lütfen işaretli alanları kontrol edin.')
      return
    }
    setSubmitting(true)
    try {
      const booking = await createBooking({
        providerId: provider.id,
        categoryId,
        scheduledAt: toLocalDateTime(selectedDay, hour),
        city,
        district: district.trim(),
        addressLine: addressLine.trim(),
        description: description.trim(),
        paymentTermsAccepted: payment.enabled ? termsAccepted : undefined,
      })
      navigation.replace('BookingSuccess', { booking })
    } catch (error) {
      setServerError(error.message)
      setErrors(error.fieldErrors ?? {})
      setSubmitting(false)
    }
  }

  return (
    <KeyboardAvoidingView
      style={styles.flex}
      behavior={Platform.OS === 'ios' ? 'padding' : undefined}
      keyboardVerticalOffset={Platform.OS === 'ios' ? 90 : 0}
    >
      <ScrollView
        style={styles.flex}
        contentContainerStyle={[styles.content, { paddingBottom: insets.bottom + 32 }]}
        keyboardShouldPersistTaps="handled"
      >
        {/* Usta */}
        <View style={styles.providerCard}>
          <Avatar uri={provider.photoUrl} firstName={provider.firstName} lastName={provider.lastName} size={54} rounded={false} />
          <View style={{ flex: 1 }}>
            <Text style={styles.providerName}>{fullName(provider)}</Text>
            <Text style={styles.providerHeadline} numberOfLines={1}>
              {provider.headline || provider.categories?.map((c) => c.name).join(', ')}
            </Text>
          </View>
          <Ionicons name="shield-checkmark" size={20} color={colors.teal500} />
        </View>

        <InlineAlert tone="error" message={serverError} />

        {/* Hizmet */}
        <Step no={1} title="Hizmet" error={errors.categoryId}>
          <View style={styles.chips}>
            {provider.categories?.map((c) => {
              const v = getCategoryVisual(c.name)
              const active = c.id === categoryId
              return (
                <Pressable
                  key={c.id}
                  style={[styles.chip, active && styles.chipActive]}
                  onPress={() => {
                    setCategoryId(c.id)
                    clearError('categoryId')
                  }}
                >
                  <MaterialCommunityIcons name={v.icon} size={17} color={active ? '#fff' : v.tint} />
                  <Text style={[styles.chipText, active && styles.chipTextActive]}>{c.name}</Text>
                </Pressable>
              )
            })}
          </View>
        </Step>

        {/* Tarih */}
        <Step no={2} title="Tarih" error={errors.scheduledAt}>
          <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={styles.dayRow}>
            {days.map((d, i) => {
              const c = dayChip(d)
              const active = i === dayIndex
              return (
                <Pressable
                  key={d.toISOString()}
                  style={[styles.day, active && styles.dayActive]}
                  onPress={() => {
                    setDayIndex(i)
                    if (hour != null) {
                      const at = new Date(d)
                      at.setHours(hour, 0, 0, 0)
                      if (at.getTime() <= Date.now()) setHour(null)
                    }
                    clearError('scheduledAt')
                  }}
                >
                  <Text style={[styles.dayName, active && styles.onDark]}>{i === 0 ? 'Bugün' : c.day}</Text>
                  <Text style={[styles.dayNum, active && styles.onDark]}>{c.date}</Text>
                  <Text style={[styles.dayMonth, active && styles.onDark]}>{c.month}</Text>
                </Pressable>
              )
            })}
          </ScrollView>
        </Step>

        {/* Saat */}
        <Step no={3} title="Saat">
          {!selectedDay ? (
            <Text style={styles.helper}>Önce bir gün seçin.</Text>
          ) : (
            <View style={styles.hours}>
              {HOURS.map((h) => {
                const past = isPastHour(h)
                const active = h === hour
                return (
                  <Pressable
                    key={h}
                    disabled={past}
                    style={[styles.hour, active && styles.hourActive, past && styles.hourPast]}
                    onPress={() => {
                      setHour(h)
                      clearError('scheduledAt')
                    }}
                  >
                    <Text style={[styles.hourText, active && styles.onDark, past && { color: colors.subtle }]}>{`${pad(h)}:00`}</Text>
                  </Pressable>
                )
              })}
            </View>
          )}
          {selectedDay && hour != null ? (
            <View style={styles.summary}>
              <Ionicons name="calendar" size={16} color={colors.teal600} />
              <Text style={styles.summaryText}>
                {longDay(selectedDay)} · {pad(hour)}:00
              </Text>
            </View>
          ) : null}
        </Step>

        {/* Adres */}
        <Step no={4} title="Adres">
          <CityPicker
            value={city}
            onChange={(c) => {
              setCity(c)
              setDistrict('')
              clearError('city')
            }}
            error={errors.city}
          />
          <TextField
            label="İlçe"
            icon="navigate-outline"
            placeholder="İlçe"
            value={district}
            onChangeText={(t) => {
              setDistrict(t)
              clearError('district')
            }}
            error={errors.district}
            maxLength={60}
          />
          {districtSuggestions.length ? (
            <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={styles.suggest}>
              {districtSuggestions.map((d) => (
                <Pressable
                  key={d}
                  style={[styles.suggestChip, d === district && styles.chipActive]}
                  onPress={() => {
                    setDistrict(d)
                    clearError('district')
                  }}
                >
                  <Text style={[styles.suggestText, d === district && styles.onDark]}>{d}</Text>
                </Pressable>
              ))}
            </ScrollView>
          ) : null}
          <TextField
            label="Açık adres"
            icon="home-outline"
            placeholder="Mahalle, sokak, bina ve daire no"
            value={addressLine}
            onChangeText={(t) => {
              setAddressLine(t)
              clearError('addressLine')
            }}
            error={errors.addressLine}
            maxLength={255}
            hint="Açık adresiniz usta randevuyu onayladıktan sonra paylaşılır."
          />
        </Step>

        {/* Açıklama */}
        <Step no={5} title="Açıklama">
          <TextField
            icon="create-outline"
            placeholder="Yapılacak işi kısaca anlatın (ör. mutfaktaki priz çalışmıyor)"
            value={description}
            onChangeText={(t) => {
              setDescription(t)
              clearError('description')
            }}
            error={errors.description}
            multiline
            maxLength={1000}
            hint={`${description.length}/1000`}
          />
        </Step>

        {payment.enabled ? (
          <Step no={6} title="Ödeme koşulları" error={errors.paymentTermsAccepted}>
            <Pressable
              style={styles.terms}
              onPress={() => {
                setTermsAccepted((v) => !v)
                clearError('paymentTermsAccepted')
              }}
              accessibilityRole="checkbox"
              accessibilityState={{ checked: termsAccepted }}
            >
              <Ionicons name={termsAccepted ? 'checkbox' : 'square-outline'} size={24} color={termsAccepted ? colors.teal500 : colors.subtle} />
              <Text style={styles.termsText}>
                <Text style={styles.termsStrong}>{formatMoney(payment.depositAmount)} kapora</Text> ödeyeceğimi ve kartımın iyzico'da
                saklanacağını kabul ediyorum. Usta işi bitirince ücreti girer, kapora düşülerek kalan tutar onayıma sunulur.{' '}
                {payment.approvalHours} saat içinde onaylamaz veya itiraz etmezsem kalan tutar kayıtlı kartımdan çekilir. Randevu
                reddedilir veya iptal edilirse kapora iade edilir.
              </Text>
            </Pressable>
          </Step>
        ) : null}

        <Button title="Randevu talebini gönder" icon="paper-plane-outline" onPress={submit} loading={submitting} />
        <Text style={styles.footnote}>Talebiniz ustaya iletilir; usta onayladığında randevunuz kesinleşir.</Text>
      </ScrollView>
    </KeyboardAvoidingView>
  )
}

function Step({ no, title, error, children }) {
  return (
    <View style={styles.step}>
      <View style={styles.stepHead}>
        <View style={styles.stepNo}>
          <Text style={styles.stepNoText}>{no}</Text>
        </View>
        <Text style={styles.stepTitle}>{title}</Text>
      </View>
      {children}
      {error ? <Text style={styles.stepError}>{error}</Text> : null}
    </View>
  )
}

const styles = StyleSheet.create({
  terms: { flexDirection: 'row', gap: 10, alignItems: 'flex-start' },
  termsText: { flex: 1, fontSize: font.sm, color: colors.text, lineHeight: 20 },
  termsStrong: { fontWeight: weight.bold, color: colors.ink },
  flex: { flex: 1, backgroundColor: colors.background },
  content: { padding: 16 },
  providerCard: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    backgroundColor: colors.surface,
    padding: 14,
    borderRadius: radius.lg,
    marginBottom: 16,
    ...shadow.sm,
  },
  providerName: { fontSize: font.lg, fontWeight: weight.bold, color: colors.ink },
  providerHeadline: { fontSize: font.sm, color: colors.teal600, fontWeight: weight.semibold, marginTop: 2 },
  step: { backgroundColor: colors.surface, borderRadius: radius.lg, padding: 16, marginBottom: 14, ...shadow.sm },
  stepHead: { flexDirection: 'row', alignItems: 'center', gap: 10, marginBottom: 14 },
  stepNo: { width: 26, height: 26, borderRadius: 13, backgroundColor: colors.navy900, alignItems: 'center', justifyContent: 'center' },
  stepNoText: { color: '#fff', fontSize: font.xs, fontWeight: weight.heavy },
  stepTitle: { fontSize: font.lg, fontWeight: weight.heavy, color: colors.ink },
  stepError: { color: colors.danger, fontSize: font.xs, marginTop: 8, fontWeight: weight.medium },
  chips: { flexDirection: 'row', flexWrap: 'wrap', gap: 8 },
  chip: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    paddingHorizontal: 14,
    paddingVertical: 10,
    borderRadius: radius.pill,
    borderWidth: 1.5,
    borderColor: colors.line,
    backgroundColor: colors.surface,
  },
  chipActive: { backgroundColor: colors.teal500, borderColor: colors.teal500 },
  chipText: { fontSize: font.sm, fontWeight: weight.semibold, color: colors.text },
  chipTextActive: { color: '#fff' },
  dayRow: { gap: 8, paddingRight: 8 },
  day: {
    width: 62,
    paddingVertical: 10,
    alignItems: 'center',
    borderRadius: radius.md,
    borderWidth: 1.5,
    borderColor: colors.line,
    backgroundColor: colors.surface,
  },
  dayActive: { backgroundColor: colors.navy900, borderColor: colors.navy900 },
  dayName: { fontSize: 11.5, color: colors.muted, fontWeight: weight.semibold },
  dayNum: { fontSize: font.xl, color: colors.ink, fontWeight: weight.heavy, marginVertical: 2 },
  dayMonth: { fontSize: 11.5, color: colors.muted },
  onDark: { color: '#fff' },
  helper: { fontSize: font.sm, color: colors.muted },
  hours: { flexDirection: 'row', flexWrap: 'wrap', gap: 8 },
  hour: {
    width: '22.5%',
    paddingVertical: 11,
    alignItems: 'center',
    borderRadius: radius.sm,
    borderWidth: 1.5,
    borderColor: colors.line,
  },
  hourActive: { backgroundColor: colors.navy900, borderColor: colors.navy900 },
  hourPast: { backgroundColor: colors.background, borderColor: colors.background },
  hourText: { fontSize: font.sm, fontWeight: weight.bold, color: colors.ink },
  summary: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
    marginTop: 14,
    padding: 10,
    borderRadius: radius.sm,
    backgroundColor: colors.teal50,
  },
  summaryText: { fontSize: font.sm, fontWeight: weight.bold, color: colors.teal600 },
  suggest: { gap: 6, marginTop: -6, marginBottom: 14 },
  suggestChip: {
    paddingHorizontal: 12,
    paddingVertical: 7,
    borderRadius: radius.pill,
    backgroundColor: colors.background,
    borderWidth: 1,
    borderColor: colors.line,
  },
  suggestText: { fontSize: font.xs, color: colors.text, fontWeight: weight.semibold },
  footnote: { fontSize: font.xs, color: colors.muted, textAlign: 'center', marginTop: 12 },
})
