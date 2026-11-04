import { ArrowRight } from 'lucide-react'
import { PATHS } from '../../utils/paths'
import CategoryCard from '../category/CategoryCard'
import Button from '../ui/Button'
import SectionHeading from '../ui/SectionHeading'
import { EmptyState, ErrorState, LoadingState } from '../ui/StatusState'
import '../category/category.css'

export default function CategoriesSection({ state }) {
  const { data, loading, error, reload } = state

  return (
    <section className="section" id="kategoriler">
      <div className="container">
        <SectionHeading
          align="left"
          eyebrow="Popüler hizmetler"
          title="Hangi konuda ustaya ihtiyacın var?"
          description="Kategoriyi seç, o alandaki ustaları hemen listele."
          action={
            <Button to={PATHS.categories} variant="secondary">
              Tüm kategoriler <ArrowRight size={16} aria-hidden="true" />
            </Button>
          }
        />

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
      </div>
    </section>
  )
}
