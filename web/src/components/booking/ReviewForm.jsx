import { Star } from 'lucide-react'
import { useState } from 'react'
import { useToast } from '../../context/ToastContext'
import { createReview } from '../../services/bookingService'
import FormField from '../form/FormField'
import Button from '../ui/Button'
import './booking.css'

const LABELS = ['', 'Çok kötü', 'Kötü', 'İdare eder', 'İyi', 'Mükemmel']

/** Tamamlanan randevu için 1-5 yıldız + yorum. Kurallar (sahiplik, tek değerlendirme) backend'de denetlenir. */
export default function ReviewForm({ bookingId, onDone, onCancel }) {
  const toast = useToast()
  const [rating, setRating] = useState(0)
  const [comment, setComment] = useState('')
  const [error, setError] = useState(null)
  const [submitting, setSubmitting] = useState(false)

  const handleSubmit = async (event) => {
    event.preventDefault()
    if (rating < 1) {
      setError('Lütfen 1 ile 5 arasında puan verin.')
      return
    }
    setSubmitting(true)
    setError(null)
    try {
      await createReview({ bookingId, rating, comment: comment.trim() })
      toast.success('Değerlendirmen için teşekkürler!')
      onDone()
    } catch (apiError) {
      setError(apiError.fieldErrors?.comment ?? apiError.message)
      setSubmitting(false)
    }
  }

  return (
    <form className="review-form" onSubmit={handleSubmit} noValidate>
      <div>
        <span className="field__label">Puanın {rating > 0 && `· ${LABELS[rating]}`}</span>
        <div className="star-input" role="radiogroup" aria-label="Puan">
          {[1, 2, 3, 4, 5].map((value) => (
            <button
              key={value}
              type="button"
              role="radio"
              aria-checked={rating === value}
              aria-label={`${value} yıldız`}
              className={value <= rating ? 'is-on' : ''}
              onClick={() => setRating(value)}
            >
              <Star size={28} />
            </button>
          ))}
        </div>
      </div>
      <FormField
        label="Yorumun"
        optional
        error={error}
        hint={`${comment.length}/1000 karakter`}
        render={(props) => (
          <textarea
            className="field__control"
            {...props}
            value={comment}
            onChange={(event) => setComment(event.target.value)}
            maxLength={1000}
            placeholder="Usta zamanında geldi mi, işini nasıl yaptı?"
          />
        )}
      />
      <div className="booking-card__actions">
        <Button type="submit" size="sm" disabled={submitting}>
          {submitting ? 'Gönderiliyor…' : 'Değerlendirmeyi Gönder'}
        </Button>
        <Button variant="ghost" size="sm" onClick={onCancel}>
          Vazgeç
        </Button>
      </div>
    </form>
  )
}
