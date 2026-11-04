import { BadgeCheck, MapPin } from 'lucide-react'
import { Link } from 'react-router-dom'
import { providerDetailPath } from '../../utils/paths'
import Button from '../ui/Button'
import RatingStars from '../ui/RatingStars'
import ProviderAvatar from './ProviderAvatar'
import './provider.css'

/** Usta kartı: backend ProviderResponse ile çalışır. */
export default function ProviderCard({ provider }) {
  const detailPath = providerDetailPath(provider.id)
  const location = [provider.district, provider.city].filter(Boolean).join(', ')
  const title = provider.headline || provider.categories?.[0]?.name || 'Usta'

  return (
    <article className="provider-card">
      <Link to={detailPath} className="provider-card__media" tabIndex={-1} aria-hidden="true">
        <ProviderAvatar provider={provider} />
        {!provider.available && <span className="provider-card__badge provider-card__badge--busy">Şu an müsait değil</span>}
      </Link>

      <div className="provider-card__body">
        <div className="provider-card__head">
          <h3>
            <Link to={detailPath}>
              {provider.firstName} {provider.lastName}
            </Link>
          </h3>
          <span className="provider-card__title">
            <BadgeCheck size={16} aria-hidden="true" /> {title}
          </span>
        </div>

        {provider.reviewCount > 0 ? (
          <RatingStars value={Number(provider.averageRating)} count={provider.reviewCount} size={15} />
        ) : (
          <span className="provider-card__new">Yeni usta · henüz değerlendirme yok</span>
        )}

        {provider.bio && <p className="provider-card__bio">{provider.bio}</p>}

        <div className="provider-card__meta">
          {location && (
            <span>
              <MapPin size={15} aria-hidden="true" /> {location}
            </span>
          )}
          {provider.experienceYears != null && <span>{provider.experienceYears} yıl deneyim</span>}
        </div>

        <Button to={detailPath} variant="secondary" block>
          Profilini İncele
        </Button>
      </div>
    </article>
  )
}
