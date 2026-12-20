import { useState } from 'react'
import { Alert, KeyboardAvoidingView, Platform, ScrollView, StyleSheet, Text, View } from 'react-native'
import { useSafeAreaInsets } from 'react-native-safe-area-context'
import InlineAlert from '../components/Alert'
import Avatar from '../components/Avatar'
import Button from '../components/Button'
import RatingStars from '../components/RatingStars'
import TextField from '../components/TextField'
import { createReview } from '../services/reviewService'
import { colors, font, radius, shadow, weight } from '../theme'
import { formatDate } from '../utils/format'
import useStatusBar from '../utils/useStatusBar'

const LABELS = ['', 'Çok kötü', 'Kötü', 'Orta', 'İyi', 'Mükemmel']

/** Tamamlanan randevu için 1-5 yıldız + yorum. Backend aynı randevunun tekrar değerlendirilmesini reddeder. */
export default function ReviewScreen({ navigation, route }) {
  useStatusBar('dark')
  const { booking } = route.params
  const insets = useSafeAreaInsets()
  const [rating, setRating] = useState(0)
  const [comment, setComment] = useState('')
  const [error, setError] = useState(null)
  const [submitting, setSubmitting] = useState(false)
  const [firstName, ...rest] = (booking.provider?.fullName ?? '').split(' ')

  const submit = async () => {
    if (!rating) {
      setError('Lütfen 1 ile 5 arasında puan verin.')
      return
    }
    setError(null)
    setSubmitting(true)
    try {
      await createReview({ bookingId: booking.id, rating, comment })
      Alert.alert('Teşekkürler!', 'Değerlendirmeniz kaydedildi.')
      navigation.goBack()
    } catch (e) {
      setError(e.fieldErrors?.comment ?? e.message)
      setSubmitting(false)
    }
  }

  return (
    <KeyboardAvoidingView style={styles.flex} behavior={Platform.OS === 'ios' ? 'padding' : undefined}>
      <ScrollView contentContainerStyle={[styles.content, { paddingBottom: insets.bottom + 24 }]} keyboardShouldPersistTaps="handled">
        <View style={styles.card}>
          <Avatar uri={booking.provider?.photoUrl} firstName={firstName} lastName={rest.join(' ')} size={72} />
          <Text style={styles.name}>{booking.provider?.fullName}</Text>
          <Text style={styles.meta}>
            {booking.category?.name} · {formatDate(booking.scheduledAt)}
          </Text>

          <Text style={styles.question}>Hizmetten ne kadar memnun kaldınız?</Text>
          <RatingStars value={rating} onChange={setRating} size={40} gap={8} />
          <Text style={styles.ratingLabel}>{rating ? LABELS[rating] : 'Yıldızlara dokunarak puan verin'}</Text>
        </View>

        <InlineAlert tone="error" message={error} />

        <TextField
          label="Yorumunuz (isteğe bağlı)"
          placeholder="Ustanın işçiliği, iletişimi ve dakikliği hakkında deneyiminizi paylaşın."
          value={comment}
          onChangeText={setComment}
          multiline
          maxLength={1000}
          hint={`${comment.length}/1000 · Yorumunuz adınız kısaltılarak yayınlanır.`}
        />
        <Button title="Gönder" icon="send" onPress={submit} loading={submitting} />
      </ScrollView>
    </KeyboardAvoidingView>
  )
}

const styles = StyleSheet.create({
  flex: { flex: 1, backgroundColor: colors.background },
  content: { padding: 16 },
  card: { backgroundColor: colors.surface, borderRadius: radius.lg, padding: 20, alignItems: 'center', marginBottom: 16, ...shadow.sm },
  name: { fontSize: font.xl, fontWeight: weight.heavy, color: colors.ink, marginTop: 12 },
  meta: { fontSize: font.sm, color: colors.muted, marginTop: 4 },
  question: { fontSize: font.md, fontWeight: weight.bold, color: colors.text, marginTop: 22, marginBottom: 12 },
  ratingLabel: { fontSize: font.sm, color: colors.muted, marginTop: 10, fontWeight: weight.semibold },
})
