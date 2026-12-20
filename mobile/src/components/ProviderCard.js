import { Ionicons } from '@expo/vector-icons'
import { Pressable, StyleSheet, Text, View } from 'react-native'
import { colors, font, radius, shadow, weight } from '../theme'
import { formatRating, fullName } from '../utils/text'
import Avatar from './Avatar'

/** Usta kartı: fotoğraf, ad, uzmanlık, puan, kısa açıklama ve profile git. */
export default function ProviderCard({ provider, onPress }) {
  const location = [provider.district, provider.city].filter(Boolean).join(', ')
  const hasReviews = provider.reviewCount > 0
  return (
    <Pressable onPress={onPress} style={({ pressed }) => [styles.card, pressed && styles.pressed]}>
      <View style={styles.top}>
        <Avatar uri={provider.photoUrl} firstName={provider.firstName} lastName={provider.lastName} size={68} rounded={false} />
        <View style={styles.info}>
          <View style={styles.nameRow}>
            <Text style={styles.name} numberOfLines={1}>
              {fullName(provider)}
            </Text>
            <Ionicons name="shield-checkmark" size={15} color={colors.teal500} />
          </View>
          <Text style={styles.headline} numberOfLines={1}>
            {provider.headline || provider.categories?.map((c) => c.name).join(', ') || 'Usta'}
          </Text>
          <View style={styles.metaRow}>
            <View style={styles.rating}>
              <Ionicons name="star" size={13} color={colors.star} />
              <Text style={styles.ratingText}>{hasReviews ? formatRating(provider.averageRating) : 'Yeni'}</Text>
              {hasReviews ? <Text style={styles.muted}>({provider.reviewCount})</Text> : null}
            </View>
            {location ? (
              <View style={styles.loc}>
                <Ionicons name="location-outline" size={13} color={colors.muted} />
                <Text style={styles.muted} numberOfLines={1}>
                  {location}
                </Text>
              </View>
            ) : null}
          </View>
        </View>
      </View>
      {provider.bio ? (
        <Text style={styles.bio} numberOfLines={2}>
          {provider.bio}
        </Text>
      ) : null}
      <View style={styles.footer}>
        <View style={[styles.pill, !provider.available && styles.pillOff]}>
          <View style={[styles.dot, { backgroundColor: provider.available ? colors.success : colors.subtle }]} />
          <Text style={[styles.pillText, !provider.available && { color: colors.muted }]}>
            {provider.available ? 'Randevu alıyor' : 'Şu an müsait değil'}
          </Text>
        </View>
        <View style={styles.cta}>
          <Text style={styles.ctaText}>Profili gör</Text>
          <Ionicons name="arrow-forward" size={15} color={colors.teal600} />
        </View>
      </View>
    </Pressable>
  )
}

const styles = StyleSheet.create({
  card: { backgroundColor: colors.surface, borderRadius: radius.lg, padding: 16, marginBottom: 14, ...shadow.md },
  pressed: { opacity: 0.9, transform: [{ scale: 0.99 }] },
  top: { flexDirection: 'row', gap: 14 },
  info: { flex: 1, justifyContent: 'center' },
  nameRow: { flexDirection: 'row', alignItems: 'center', gap: 6 },
  name: { fontSize: font.lg, fontWeight: weight.bold, color: colors.ink, flexShrink: 1 },
  headline: { fontSize: font.sm, color: colors.teal600, fontWeight: weight.semibold, marginTop: 2 },
  metaRow: { flexDirection: 'row', alignItems: 'center', gap: 12, marginTop: 6 },
  rating: { flexDirection: 'row', alignItems: 'center', gap: 3 },
  ratingText: { fontSize: font.sm, fontWeight: weight.bold, color: colors.ink },
  loc: { flexDirection: 'row', alignItems: 'center', gap: 2, flexShrink: 1 },
  muted: { fontSize: font.xs, color: colors.muted },
  bio: { fontSize: font.sm, color: colors.muted, lineHeight: 19, marginTop: 12 },
  footer: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    marginTop: 14,
    paddingTop: 12,
    borderTopWidth: 1,
    borderTopColor: colors.line,
  },
  pill: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    backgroundColor: colors.successSoft,
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: radius.pill,
  },
  pillOff: { backgroundColor: '#eef2f7' },
  dot: { width: 7, height: 7, borderRadius: 4 },
  pillText: { fontSize: font.xs, fontWeight: weight.semibold, color: colors.success },
  cta: { flexDirection: 'row', alignItems: 'center', gap: 4 },
  ctaText: { fontSize: font.sm, fontWeight: weight.bold, color: colors.teal600 },
})
