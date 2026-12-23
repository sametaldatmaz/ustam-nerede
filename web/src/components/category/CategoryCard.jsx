import { Link } from 'react-router-dom'
import { getCategoryVisual } from '../../data/categoryVisuals'
import { providerListPath } from '../../utils/paths'
import './category.css'

export default function CategoryCard({ category }) {
  const Icon = getCategoryVisual(category.name).icon

  return (
    <Link to={providerListPath({ categoryId: category.id })} className="category-card">
      <h3>
        <Icon size={20} aria-hidden="true" /> {category.name}
      </h3>
      {category.description && <p>{category.description}</p>}
    </Link>
  )
}
