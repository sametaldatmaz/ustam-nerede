import { initials } from '../../utils/text'
import SmartImage from '../ui/SmartImage'
import './provider.css'

/** Usta fotoğrafı (profildeki photoUrl); fotoğraf yoksa veya yüklenemezse baş harfler gösterilir. */
export default function ProviderAvatar({ provider, className = '', eager = false }) {
  const src = provider.photoUrl || null

  return (
    <SmartImage
      key={src ?? 'no-photo'}
      className={`provider-avatar ${className}`}
      src={src}
      eager={eager}
      alt={`${provider.firstName} ${provider.lastName} profil fotoğrafı`}
      fallback={<span className="provider-avatar__initials">{initials(provider.firstName, provider.lastName)}</span>}
    />
  )
}
