import { ArrowRight } from 'lucide-react'
import { Link } from 'react-router-dom'
import { getCategoryVisual } from '../../data/categoryVisuals'
import { unsplash } from '../../utils/images'
import { providerListPath } from '../../utils/paths'
import SmartImage from '../ui/SmartImage'
import './category.css'

export default function CategoryCard({ category, compact = false }) {
  const visual = getCategoryVisual(category.name)
  const Icon = visual.icon

  return (
    <Link
      to={providerListPath({ categoryId: category.id })}
      className={`category-card ${compact ? 'category-card--compact' : ''}`}
      style={{ '--tint': visual.tint }}
    >
      <SmartImage
        className="category-card__media"
        src={unsplash(visual.photoId, { width: 640, height: 420 })}
        alt={`${category.name} hizmeti temsili görseli`}
        fallback={<Icon size={40} />}
      />
      <div className="category-card__body">
        <span className="category-card__icon" aria-hidden="true">
          <Icon size={22} />
        </span>
        <h3>{category.name}</h3>
        {!compact && category.description && <p>{category.description}</p>}
        <span className="category-card__cta">
          Ustaları gör <ArrowRight size={16} aria-hidden="true" />
        </span>
      </div>
    </Link>
  )
}
