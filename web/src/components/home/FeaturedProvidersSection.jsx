import { ArrowRight, UserPlus } from 'lucide-react'
import { useAsync } from '../../hooks/useAsync'
import { fetchProviders } from '../../services/providerService'
import { PATHS } from '../../utils/paths'
import ProviderCard from '../provider/ProviderCard'
import Button from '../ui/Button'
import SectionHeading from '../ui/SectionHeading'
import { EmptyState, ErrorState, LoadingState } from '../ui/StatusState'
import '../provider/provider.css'

/** Backend listeyi en yüksek puanlı ustalardan başlayarak sıralar; ilk 6 usta öne çıkarılır. */
export default function FeaturedProvidersSection() {
  const { data, loading, error, reload } = useAsync(() => fetchProviders({ size: 6 }), [])

  return (
    <section className="section section--soft">
      <div className="container">
        <SectionHeading
          align="left"
          eyebrow="Öne çıkan ustalar"
          title="Müşterilerin en çok beğendiği ustalar"
          description="Profilleri incele, puanlarını ve yorumlarını gör, sana uygun ustayı seç."
          action={
            <Button to={PATHS.providers} variant="secondary">
              Tüm ustalar <ArrowRight size={16} aria-hidden="true" />
            </Button>
          }
        />

        {loading && <LoadingState label="Ustalar yükleniyor…" />}
        {error && <ErrorState error={error} onRetry={reload} />}
        {data && data.content.length === 0 && (
          <EmptyState
            title="Henüz onaylanmış usta yok"
            description="Platforma katılan ustalar yönetici onayından sonra burada listelenir."
            action={
              <Button to={PATHS.register} size="sm">
                <UserPlus size={16} aria-hidden="true" /> Usta olarak katıl
              </Button>
            }
          />
        )}
        {data && data.content.length > 0 && (
          <div className="provider-grid">
            {data.content.map((provider) => (
              <ProviderCard key={provider.id} provider={provider} />
            ))}
          </div>
        )}
      </div>
    </section>
  )
}
