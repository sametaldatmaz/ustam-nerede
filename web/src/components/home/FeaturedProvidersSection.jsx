import { Link } from 'react-router-dom'
import { useAsync } from '../../hooks/useAsync'
import { fetchProviders } from '../../services/providerService'
import { PATHS } from '../../utils/paths'
import ProviderCard from '../provider/ProviderCard'
import { EmptyState, ErrorState, LoadingState } from '../ui/StatusState'

export default function FeaturedProvidersSection() {
  const { data, loading, error, reload } = useAsync(() => fetchProviders({ size: 6 }), [])

  return (
    <section className="home__section">
      <div className="home__head">
        <h2>Ustalar</h2>
        <Link to={PATHS.providers}>Tüm ustalar</Link>
      </div>

      {loading && <LoadingState label="Ustalar yükleniyor…" />}
      {error && <ErrorState error={error} onRetry={reload} />}
      {data && data.content.length === 0 && (
        <EmptyState
          title="Henüz onaylanmış usta yok"
          description="Ustalar yönetici onayından sonra burada listelenir."
        />
      )}
      {data && data.content.length > 0 && (
        <div className="provider-grid">
          {data.content.map((provider) => (
            <ProviderCard key={provider.id} provider={provider} />
          ))}
        </div>
      )}
    </section>
  )
}
