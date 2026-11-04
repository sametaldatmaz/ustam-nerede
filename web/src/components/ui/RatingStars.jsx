import { Star } from 'lucide-react'
import { formatRating } from '../../utils/text'
import './ui.css'

export default function RatingStars({ value = 0, count, size = 16, showValue = true }) {
  const rounded = Math.round(value)

  return (
    <span className="rating" aria-label={`5 üzerinden ${formatRating(value)} puan`}>
      <span className="rating__stars" aria-hidden="true">
        {[1, 2, 3, 4, 5].map((index) => (
          <Star key={index} size={size} className={index <= rounded ? 'is-filled' : ''} />
        ))}
      </span>
      {showValue && <strong className="rating__value">{formatRating(value)}</strong>}
      {count != null && <span className="rating__count">({count} değerlendirme)</span>}
    </span>
  )
}
