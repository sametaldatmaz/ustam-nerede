import { ArrowLeft, BadgeCheck, Briefcase, CalendarCheck, MapPin, MessageSquareText, ShieldCheck } from 'lucide-react'
import { Link, useParams } from 'react-router-dom'
import ProviderAvatar from '../components/provider/ProviderAvatar'
import Button from '../components/ui/Button'
import RatingStars from '../components/ui/RatingStars'
import { EmptyState, ErrorState, LoadingState } from '../components/ui/StatusState'
import { useAuth } from '../context/AuthContext'
import { getCategoryVisual } from '../data/categoryVisuals'
import { useAsync } from '../hooks/useAsync'
import { fetchProvider, fetchProviderReviews } from '../services/providerService'
import { formatDate } from '../utils/format'
import { PATHS, bookingPath, providerListPath } from '../utils/paths'
import './pages.css'

export default function ProviderDetailPage() {
  const { id } = useParams()
  const { hasRole, isAuthenticated } = useAuth()
  const { data, loading, error, reload } = useAsync(async () => {
    const [provider, reviews] = await Promise.all([fetchProvider(id), fetchProviderReviews(id)])
    return { provider, reviews }
  }, [id])

  if (loading) {
    return (
      <main className="page container section">
        <LoadingState label="Usta profili yükleniyor…" />
      </main>
    )
  }

  if (error) {
    return (
      <main className="page container section">
        {error.status === 404 ? (
          <EmptyState
            title="Usta bulunamadı"
            description="Bu profil kaldırılmış veya henüz yönetici onayından geçmemiş olabilir."
            action={
              <Button to={PATHS.providers} variant="secondary" size="sm">
                Ustalara dön
              </Button>
            }
          />
        ) : (
          <ErrorState error={error} onRetry={reload} />
        )}
      </main>
    )
  }

  const { provider, reviews } = data
  const location = [provider.district, provider.city].filter(Boolean).join(', ')
  const fullName = `${provider.firstName} ${provider.lastName}`
  const title = provider.headline || provider.categories[0]?.name || 'Usta'
  // Randevuyu yalnızca müşteri hesabı oluşturabilir; giriş yapmamış kullanıcı giriş sayfasına yönlendirilir.
  const canBook = provider.available && (!isAuthenticated || hasRole('CUSTOMER'))

  const bookingButton = (block = false) =>
    canBook ? (
      <Button to={bookingPath(provider.id)} size="lg" block={block}>
        <CalendarCheck size={18} aria-hidden="true" /> Randevu Oluştur
      </Button>
    ) : (
      <p className="booking-note">
        {provider.available
          ? 'Randevu oluşturmak için müşteri hesabıyla giriş yapmalısınız.'
          : 'Bu usta şu anda yeni randevu kabul etmiyor.'}
      </p>
    )

  return (
    <main className="page provider-detail">
      <section className="provider-detail__hero">
        <div className="container">
          <Link to={PATHS.providers} className="back-link">
            <ArrowLeft size={16} aria-hidden="true" /> Tüm ustalar
          </Link>

          <div className="provider-detail__head">
            <div className="provider-detail__photo">
              <ProviderAvatar provider={provider} eager />
            </div>

            <div className="provider-detail__intro">
              <h1>{fullName}</h1>
              <p className="provider-detail__title">
                <BadgeCheck size={18} aria-hidden="true" /> {title}
              </p>
              {provider.reviewCount > 0 ? (
                <RatingStars value={Number(provider.averageRating)} count={provider.reviewCount} size={18} />
              ) : (
                <span className="muted">Henüz değerlendirme yok</span>
              )}

              <ul className="provider-detail__facts">
                {location && (
                  <li>
                    <MapPin size={17} aria-hidden="true" /> {location}
                  </li>
                )}
                {provider.experienceYears != null && (
                  <li>
                    <Briefcase size={17} aria-hidden="true" /> {provider.experienceYears} yıl deneyim
                  </li>
                )}
                <li>
                  <ShieldCheck size={17} aria-hidden="true" /> Yönetici onaylı profil
                </li>
              </ul>

              <div className="provider-detail__actions">{bookingButton()}</div>
            </div>
          </div>
        </div>
      </section>

      <section className="section provider-detail__body">
        <div className="container provider-detail__grid">
          <div className="provider-detail__main">
            <article className="panel">
              <h2>Hakkında</h2>
              <p className="pre-line">{provider.bio || 'Usta henüz tanıtım yazısı eklemedi.'}</p>
            </article>

            <article className="panel">
              <h2>Hizmet Kategorileri</h2>
              {provider.categories.length === 0 ? (
                <p className="muted">Usta henüz hizmet kategorisi seçmedi.</p>
              ) : (
                <div className="chip-row chip-row--static">
                  {provider.categories.map((category) => {
                    const Icon = getCategoryVisual(category.name).icon
                    return (
                      <Link key={category.id} to={providerListPath({ categoryId: category.id })} className="chip">
                        <Icon size={15} aria-hidden="true" /> {category.name}
                      </Link>
                    )
                  })}
                </div>
              )}
            </article>

            <article className="panel" id="yorumlar">
              <div className="panel__head">
                <h2>Değerlendirmeler</h2>
              </div>
              {provider.reviewCount > 0 && (
                <RatingStars value={Number(provider.averageRating)} count={provider.reviewCount} />
              )}

              {reviews.content.length === 0 ? (
                <p className="muted">
                  <MessageSquareText size={16} aria-hidden="true" /> Bu usta için henüz değerlendirme yok. Değerlendirmeler
                  tamamlanan randevulardan sonra yapılır.
                </p>
              ) : (
                <ul className="review-list">
                  {reviews.content.map((review) => (
                    <li key={review.id} className="review">
                      <div className="review__head">
                        <span className="review__avatar" aria-hidden="true">
                          {review.customerName.charAt(0)}
                        </span>
                        <div>
                          <strong>{review.customerName}</strong>
                          <RatingStars value={review.rating} size={14} showValue={false} />
                        </div>
                        <span className="review__date">{formatDate(review.createdAt)}</span>
                      </div>
                      {review.comment && <p>{review.comment}</p>}
                    </li>
                  ))}
                </ul>
              )}
            </article>
          </div>

          <aside className="booking-aside">
            <div className="booking-aside__card">
              <h2>Doğrudan randevu al</h2>
              <p>
                {provider.firstName} ustadan teklif beklemeden, sana uygun tarih ve saat için randevu oluşturabilirsin.
              </p>
              <ul>
                <li>Ustanı kendin seçersin</li>
                <li>Tarih ve saati sen belirlersin</li>
                <li>Randevu durumunu takip edersin</li>
              </ul>
              {bookingButton(true)}
            </div>
          </aside>
        </div>
      </section>
    </main>
  )
}
