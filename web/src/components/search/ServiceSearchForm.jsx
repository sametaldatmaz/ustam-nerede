import { LayoutGrid, Map as MapIcon, Search } from 'lucide-react'
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { CITIES } from '../../data/turkeyCities'
import { providerListPath } from '../../utils/paths'
import Button from '../ui/Button'
import './search.css'

/**
 * Kategori + il ile usta arama (backend GET /api/providers?categoryId=&city=).
 * Gönderildiğinde usta listesine filtreli yönlendirir.
 */
export default function ServiceSearchForm({ categories = [], initial = {}, variant = 'hero', onSearch }) {
  const navigate = useNavigate()
  const [categoryId, setCategoryId] = useState(initial.categoryId ?? '')
  const [city, setCity] = useState(initial.city ?? '')

  const handleSubmit = (event) => {
    event.preventDefault()
    const filters = { categoryId, city }
    if (onSearch) onSearch(filters)
    else navigate(providerListPath(filters))
  }

  return (
    <form className={`search-form search-form--${variant}`} onSubmit={handleSubmit} role="search">
      <label className="search-form__field">
        <span className="search-form__label">
          <LayoutGrid size={15} aria-hidden="true" /> Hizmet
        </span>
        <select value={categoryId} onChange={(event) => setCategoryId(event.target.value)}>
          <option value="">Tüm hizmetler</option>
          {categories.map((category) => (
            <option key={category.id} value={category.id}>
              {category.name}
            </option>
          ))}
        </select>
      </label>

      <label className="search-form__field">
        <span className="search-form__label">
          <MapIcon size={15} aria-hidden="true" /> İl
        </span>
        <select value={city} onChange={(event) => setCity(event.target.value)}>
          <option value="">Tüm iller</option>
          {CITIES.map((name) => (
            <option key={name} value={name}>
              {name}
            </option>
          ))}
        </select>
      </label>

      <Button type="submit" size="lg" className="search-form__submit">
        <Search size={18} aria-hidden="true" /> Usta Ara
      </Button>
    </form>
  )
}
