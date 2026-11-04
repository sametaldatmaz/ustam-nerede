import { useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import ProviderCard from '../components/provider/ProviderCard'
import ServiceSearchForm from '../components/search/ServiceSearchForm'
import Button from '../components/ui/Button'
import { EmptyState, ErrorState, LoadingState } from '../components/ui/StatusState'
import { getCategoryVisual } from '../data/categoryVisuals'
import { useAsync } from '../hooks/useAsync'
import { fetchCategories } from '../services/categoryService'
import { fetchProviders } from '../services/providerService'
import { PATHS, providerListPath } from '../utils/paths'
import '../components/provider/provider.css'
import './pages.css'

const PAGE_SIZE = 12

export default function ProvidersPage() {
  const [searchParams] = useSearchParams()
  const navigate = useNavigate()
  const categoryId = searchParams.get('kategori') ?? ''
  const city = searchParams.get('il') ?? ''

  const categories = useAsync(() => fetchCategories(), [])
  const firstPage = useAsync(() => fetchProviders({ categoryId, city, size: PAGE_SIZE }), [categoryId, city])

  // "Daha fazla göster" ile eklenen sayfalar; filtre değişince sıfırlanır.
  const filterKey = `${categoryId}|${city}`
  const [extra, setExtra] = useState({ key: filterKey, pages: [], loading: false, error: null })
  const extraPages = extra.key === filterKey ? extra.pages : []

  const category = categories.data?.find((item) => String(item.id) === categoryId)
  const heading = category ? `${category.name} Ustaları` : 'Tüm Ustalar'
  const providers = firstPage.data ? [firstPage.data, ...extraPages].flatMap((page) => page.content) : []
  const lastPage = extraPages.at(-1) ?? firstPage.data
  const hasMore = lastPage && lastPage.page + 1 < lastPage.totalPages

  const loadMore = async () => {
    setExtra({ key: filterKey, pages: extraPages, loading: true, error: null })
    try {
      const next = await fetchProviders({ categoryId, city, page: lastPage.page + 1, size: PAGE_SIZE })
      setExtra({ key: filterKey, pages: [...extraPages, next], loading: false, error: null })
    } catch (error) {
      setExtra({ key: filterKey, pages: extraPages, loading: false, error })
    }
  }

  return (
    <main className="page">
      <section className="page-hero">
        <div className="container">
          <h1>{heading}</h1>
          <p>
            {city ? `${city} ilinde hizmet veren` : 'Hizmet veren'} ustaları incele, profillerine göz at ve doğrudan
            randevu oluştur.
          </p>
          <div className="providers-search">
            <ServiceSearchForm
              key={filterKey}
              variant="inline"
              categories={categories.data ?? []}
              initial={{ categoryId, city }}
              onSearch={(filters) => navigate(providerListPath(filters))}
            />
          </div>
        </div>
      </section>

      <section className="section providers-section">
        <div className="container">
          {categories.data && (
            <nav className="chip-row" aria-label="Kategoriye göre filtrele">
              <Link to={providerListPath({ city })} className={`chip ${!categoryId ? 'is-active' : ''}`}>
                Tümü
              </Link>
              {categories.data.map((item) => {
                const Icon = getCategoryVisual(item.name).icon
                return (
                  <Link
                    key={item.id}
                    to={providerListPath({ categoryId: item.id, city })}
                    className={`chip ${String(item.id) === categoryId ? 'is-active' : ''}`}
                  >
                    <Icon size={15} aria-hidden="true" /> {item.name}
                  </Link>
                )
              })}
            </nav>
          )}

          {firstPage.loading && <LoadingState label="Ustalar yükleniyor…" />}
          {firstPage.error && <ErrorState error={firstPage.error} onRetry={firstPage.reload} />}

          {firstPage.data && (
            <>
              <p className="results-count">
                <strong>{firstPage.data.totalElements}</strong> usta bulundu
              </p>

              {providers.length === 0 ? (
                <EmptyState
                  title="Bu kriterlere uygun usta bulunamadı"
                  description="Farklı bir il seçmeyi veya tüm kategorilere bakmayı deneyebilirsin."
                  action={
                    <Button to={PATHS.providers} variant="secondary" size="sm">
                      Filtreleri temizle
                    </Button>
                  }
                />
              ) : (
                <div className="provider-grid">
                  {providers.map((provider) => (
                    <ProviderCard key={provider.id} provider={provider} />
                  ))}
                </div>
              )}

              {extra.error && <ErrorState error={extra.error} onRetry={loadMore} />}
              {hasMore && (
                <div className="load-more">
                  <Button variant="secondary" onClick={loadMore} disabled={extra.loading}>
                    {extra.loading ? 'Yükleniyor…' : 'Daha fazla göster'}
                  </Button>
                </div>
              )}
            </>
          )}
        </div>
      </section>
    </main>
  )
}
