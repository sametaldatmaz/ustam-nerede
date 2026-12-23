import { Link } from 'react-router-dom'
import { providerDetailPath } from '../../utils/paths'
import Button from '../ui/Button'
import RatingStars from '../ui/RatingStars'
import ProviderAvatar from './ProviderAvatar'
import './provider.css'

export default function ProviderCard({ provider }) {
  const detailPath = providerDetailPath(provider.id)
  const location = [provider.city, provider.district].filter(Boolean).join(' / ')
  const title = provider.headline || provider.categories?.[0]?.name || 'Usta'

  return (
    <article className="provider-card">
      <div className="provider-card__head">
        <div className="provider-card__photo">
          <ProviderAvatar provider={provider} />
        </div>
        <div>
          <h3>
            <Link to={detailPath}>
              {provider.firstName} {provider.lastName}
            </Link>
          </h3>
          <span className="provider-card__title">{title}</span>
        </div>
      </div>

      {location && <p className="provider-card__muted">{location}</p>}
      {provider.experienceYears != null && <p className="provider-card__muted">{provider.experienceYears} yıl deneyim</p>}
      {provider.reviewCount > 0 ? (
        <RatingStars value={Number(provider.averageRating)} count={provider.reviewCount} size={15} />
      ) : (
        <p className="provider-card__muted">Henüz yorum yok</p>
      )}
      {!provider.available && <p className="provider-card__busy">Şu an müsait değil</p>}

      <Button to={detailPath} size="sm" className="provider-card__link">
        Profili Gör
      </Button>
    </article>
  )
}
