import { Link } from 'react-router-dom'
import { PATHS } from '../../utils/paths'
import CategoryCard from '../category/CategoryCard'
import { EmptyState, ErrorState, LoadingState } from '../ui/StatusState'

export default function CategoriesSection({ state }) {
  const { data, loading, error, reload } = state

  return (
    <section className="home__section" id="kategoriler">
      <div className="home__head">
        <h2>Hizmetler</h2>
        <Link to={PATHS.categories}>Tüm kategoriler</Link>
      </div>

      {loading && <LoadingState label="Kategoriler yükleniyor…" />}
      {error && <ErrorState error={error} onRetry={reload} />}
      {data && data.length === 0 && <EmptyState title="Henüz hizmet kategorisi eklenmedi" />}
      {data && data.length > 0 && (
        <div className="category-grid">
          {data.slice(0, 8).map((category) => (
            <CategoryCard key={category.id} category={category} />
          ))}
        </div>
      )}
    </section>
  )
}
