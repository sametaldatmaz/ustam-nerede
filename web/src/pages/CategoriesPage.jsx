import CategoryCard from '../components/category/CategoryCard'
import { EmptyState, ErrorState, LoadingState } from '../components/ui/StatusState'
import { useAsync } from '../hooks/useAsync'
import { fetchCategories } from '../services/categoryService'
import '../components/category/category.css'

export default function CategoriesPage() {
  const { data, loading, error, reload } = useAsync(() => fetchCategories(), [])

  return (
    <main className="page">
      <section className="page-hero">
        <div className="container">
          <h1>Hizmet Kategorileri</h1>
          <p>İhtiyacın olan hizmeti seç; o alanda çalışan ustaları hemen listeleyelim.</p>
        </div>
      </section>

      <section className="section">
        <div className="container">
          {loading && <LoadingState label="Kategoriler yükleniyor…" />}
          {error && <ErrorState error={error} onRetry={reload} />}
          {data && data.length === 0 && <EmptyState title="Henüz kategori eklenmedi" />}
          {data && data.length > 0 && (
            <div className="category-grid">
              {data.map((category) => (
                <CategoryCard key={category.id} category={category} />
              ))}
            </div>
          )}
        </div>
      </section>
    </main>
  )
}
