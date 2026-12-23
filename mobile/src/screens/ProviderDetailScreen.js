import { Ionicons, MaterialCommunityIcons } from '@expo/vector-icons'
import { LinearGradient } from 'expo-linear-gradient'
import { useState } from 'react'
import { Image, Pressable, ScrollView, StyleSheet, Text, View } from 'react-native'
import { useSafeAreaInsets } from 'react-native-safe-area-context'
import Avatar from '../components/Avatar'
import { photoUri } from '../config/env'
import Button from '../components/Button'
import RatingStars from '../components/RatingStars'
import { ErrorState, LoadingState } from '../components/StateView'
import { useAuth } from '../context/AuthContext'
import { getCategoryVisual } from '../data/categoryVisuals'
import { fetchProvider, fetchProviderReviews } from '../services/providerService'
import { colors, font, radius, shadow, weight } from '../theme'
import { formatDate } from '../utils/format'
import { formatRating, fullName } from '../utils/text'
import useAsync from '../utils/useAsync'
import useStatusBar from '../utils/useStatusBar'

export default function ProviderDetailScreen({ navigation, route }) {
  useStatusBar('light')
  const { providerId } = route.params
  const insets = useSafeAreaInsets()
  const { isCustomer } = useAuth()
  const provider = useAsync(() => fetchProvider(providerId), [providerId])
  const reviews = useAsync(() => fetchProviderReviews(providerId, { size: 10 }), [providerId])
  const [photoFailed, setPhotoFailed] = useState(false)

  const back = (
    <Pressable style={[styles.back, { top: insets.top + 8 }]} onPress={() => navigation.goBack()} accessibilityLabel="Geri">
      <Ionicons name="chevron-back" size={24} color="#fff" />
    </Pressable>
  )

  if (provider.loading) return <LoadingState message="Usta profili yükleniyor..." />
  if (provider.error) {
    return (
      <View style={[styles.flex, { paddingTop: insets.top + 60 }]}>
        <ErrorState message={provider.error.message} onRetry={provider.reload} />
        <Button title="Geri dön" variant="ghost" onPress={() => navigation.goBack()} />
      </View>
    )
  }

  const p = provider.data
  const location = [p.district, p.city].filter(Boolean).join(', ')
  const hasReviews = p.reviewCount > 0
  const canBook = isCustomer && p.available

  return (
    <View style={styles.flex}>
      <ScrollView contentContainerStyle={{ paddingBottom: 120 + insets.bottom }}>
        <View style={styles.cover}>
          {p.photoUrl && !photoFailed ? (
            <Image source={{ uri: photoUri(p.photoUrl) }} style={StyleSheet.absoluteFill} onError={() => setPhotoFailed(true)} />
          ) : (
            <LinearGradient colors={[colors.navy900, colors.navy700]} style={[StyleSheet.absoluteFill, styles.coverFallback]}>
              <Avatar firstName={p.firstName} lastName={p.lastName} size={120} />
            </LinearGradient>
          )}
          <LinearGradient colors={['rgba(6,22,48,0.35)', 'transparent', 'rgba(6,22,48,0.85)']} style={StyleSheet.absoluteFill} />
          <View style={styles.coverText}>
            <View style={styles.nameRow}>
              <Text style={styles.name}>{fullName(p)}</Text>
              <Ionicons name="shield-checkmark" size={20} color={colors.teal400} />
            </View>
            <Text style={styles.headline}>{p.headline || p.categories?.map((c) => c.name).join(', ')}</Text>
          </View>
        </View>

        <View style={styles.stats}>
          <Stat
            icon={<Ionicons name="star" size={18} color={colors.star} />}
            value={hasReviews ? formatRating(p.averageRating) : 'Yeni'}
            label={hasReviews ? `${p.reviewCount} değerlendirme` : 'Henüz puan yok'}
          />
          <View style={styles.divider} />
          <Stat
            icon={<Ionicons name="briefcase-outline" size={18} color={colors.teal600} />}
            value={p.experienceYears != null ? `${p.experienceYears} yıl` : '—'}
            label="Deneyim"
          />
          <View style={styles.divider} />
          <Stat
            icon={<View style={[styles.dot, { backgroundColor: p.available ? colors.success : colors.subtle }]} />}
            value={p.available ? 'Müsait' : 'Kapalı'}
            label="Randevu"
          />
        </View>

        <Section title="Hakkında">
          <Text style={styles.body}>{p.bio || 'Usta henüz tanıtım yazısı eklemedi.'}</Text>
        </Section>

        <Section title="Hizmet kategorileri">
          <View style={styles.chips}>
            {p.categories?.map((c) => {
              const v = getCategoryVisual(c.name)
              return (
                <View key={c.id} style={styles.chip}>
                  <MaterialCommunityIcons name={v.icon} size={16} color={v.tint} />
                  <Text style={styles.chipText}>{c.name}</Text>
                </View>
              )
            })}
          </View>
        </Section>

        <Section title="Hizmet bölgesi">
          <View style={styles.locRow}>
            <View style={styles.locIcon}>
              <Ionicons name="location" size={20} color={colors.teal600} />
            </View>
            <Text style={styles.body}>{location || 'Belirtilmemiş'}</Text>
          </View>
        </Section>

        <Section title={`Yorumlar${hasReviews ? ` (${p.reviewCount})` : ''}`}>
          {reviews.loading ? (
            <Text style={styles.muted}>Yorumlar yükleniyor...</Text>
          ) : reviews.error ? (
            <Text style={[styles.muted, { color: colors.danger }]}>{reviews.error.message}</Text>
          ) : !reviews.data?.content?.length ? (
            <View style={styles.noReview}>
              <Ionicons name="chatbubbles-outline" size={22} color={colors.subtle} />
              <Text style={styles.muted}>Henüz yorum bulunmuyor.</Text>
            </View>
          ) : (
            reviews.data.content.map((r) => (
              <View key={r.id} style={styles.review}>
                <View style={styles.reviewHead}>
                  <View style={styles.reviewAvatar}>
                    <Text style={styles.reviewInitial}>{r.customerName?.charAt(0) ?? '?'}</Text>
                  </View>
                  <View style={{ flex: 1 }}>
                    <Text style={styles.reviewName}>{r.customerName}</Text>
                    <Text style={styles.reviewDate}>{formatDate(r.createdAt)}</Text>
                  </View>
                  <RatingStars value={r.rating} size={13} />
                </View>
                {r.comment ? <Text style={styles.reviewText}>{r.comment}</Text> : null}
              </View>
            ))
          )}
        </Section>
      </ScrollView>

      {back}

      <View style={[styles.bottomBar, { paddingBottom: insets.bottom + 12 }]}>
        {!isCustomer ? (
          <Text style={styles.barNote}>Randevu oluşturma yalnızca müşteri hesaplarına açıktır.</Text>
        ) : !p.available ? (
          <Text style={styles.barNote}>Bu usta şu anda yeni randevu kabul etmiyor.</Text>
        ) : null}
        <Button
          title="Randevu Oluştur"
          icon="calendar"
          disabled={!canBook}
          onPress={() => navigation.navigate('BookingCreate', { provider: p })}
        />
      </View>
    </View>
  )
}

function Stat({ icon, value, label }) {
  return (
    <View style={styles.stat}>
      <View style={styles.statTop}>
        {icon}
        <Text style={styles.statValue}>{value}</Text>
      </View>
      <Text style={styles.statLabel}>{label}</Text>
    </View>
  )
}

function Section({ title, children }) {
  return (
    <View style={styles.section}>
      <Text style={styles.sectionTitle}>{title}</Text>
      {children}
    </View>
  )
}

const styles = StyleSheet.create({
  flex: { flex: 1, backgroundColor: colors.background },
  cover: { height: 340, backgroundColor: colors.navy900, justifyContent: 'flex-end' },
  coverFallback: { alignItems: 'center', justifyContent: 'center' },
  coverText: { padding: 20, paddingBottom: 46 },
  nameRow: { flexDirection: 'row', alignItems: 'center', gap: 8 },
  name: { color: '#fff', fontSize: 28, fontWeight: weight.heavy, letterSpacing: -0.6, flexShrink: 1 },
  headline: { color: colors.teal400, fontSize: font.md, fontWeight: weight.semibold, marginTop: 4 },
  back: {
    position: 'absolute',
    left: 14,
    width: 42,
    height: 42,
    borderRadius: 14,
    backgroundColor: 'rgba(6,22,48,0.45)',
    alignItems: 'center',
    justifyContent: 'center',
  },
  stats: {
    flexDirection: 'row',
    marginHorizontal: 16,
    marginTop: -28,
    backgroundColor: colors.surface,
    borderRadius: radius.lg,
    paddingVertical: 16,
    ...shadow.md,
  },
  stat: { flex: 1, alignItems: 'center' },
  statTop: { flexDirection: 'row', alignItems: 'center', gap: 6 },
  statValue: { fontSize: font.lg, fontWeight: weight.heavy, color: colors.ink },
  statLabel: { fontSize: 11.5, color: colors.muted, marginTop: 3 },
  divider: { width: 1, backgroundColor: colors.line },
  dot: { width: 10, height: 10, borderRadius: 5 },
  section: { marginHorizontal: 16, marginTop: 22 },
  sectionTitle: { fontSize: font.lg, fontWeight: weight.heavy, color: colors.ink, marginBottom: 10 },
  body: { fontSize: font.md, color: colors.text, lineHeight: 23, flexShrink: 1 },
  muted: { fontSize: font.sm, color: colors.muted },
  chips: { flexDirection: 'row', flexWrap: 'wrap', gap: 8 },
  chip: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    backgroundColor: colors.surface,
    borderWidth: 1,
    borderColor: colors.line,
    paddingHorizontal: 12,
    paddingVertical: 8,
    borderRadius: radius.pill,
  },
  chipText: { fontSize: font.sm, fontWeight: weight.semibold, color: colors.text },
  locRow: { flexDirection: 'row', alignItems: 'center', gap: 12 },
  locIcon: { width: 40, height: 40, borderRadius: 12, backgroundColor: colors.teal50, alignItems: 'center', justifyContent: 'center' },
  noReview: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
    padding: 16,
    backgroundColor: colors.surface,
    borderRadius: radius.md,
  },
  review: { backgroundColor: colors.surface, borderRadius: radius.md, padding: 14, marginBottom: 10, ...shadow.sm },
  reviewHead: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  reviewAvatar: { width: 36, height: 36, borderRadius: 18, backgroundColor: colors.navy100, alignItems: 'center', justifyContent: 'center' },
  reviewInitial: { fontWeight: weight.heavy, color: colors.navy700 },
  reviewName: { fontSize: font.sm, fontWeight: weight.bold, color: colors.ink },
  reviewDate: { fontSize: font.xs, color: colors.muted, marginTop: 1 },
  reviewText: { fontSize: font.sm, color: colors.text, lineHeight: 20, marginTop: 10 },
  bottomBar: {
    position: 'absolute',
    left: 0,
    right: 0,
    bottom: 0,
    paddingHorizontal: 16,
    paddingTop: 12,
    backgroundColor: colors.surface,
    borderTopWidth: 1,
    borderTopColor: colors.line,
    ...shadow.lg,
  },
  barNote: { fontSize: font.xs, color: colors.muted, textAlign: 'center', marginBottom: 8 },
})
