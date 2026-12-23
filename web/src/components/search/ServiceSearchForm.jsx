import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { CITIES } from '../../data/turkeyCities'
import { providerListPath } from '../../utils/paths'
import Button from '../ui/Button'
import './search.css'

export default function ServiceSearchForm({ categories = [], initial = {}, onSearch }) {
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
    <form className="search-form" onSubmit={handleSubmit} role="search">
      <label className="search-form__field">
        <span className="search-form__label">Hizmet</span>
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
        <span className="search-form__label">İl</span>
        <select value={city} onChange={(event) => setCity(event.target.value)}>
          <option value="">Tüm iller</option>
          {CITIES.map((name) => (
            <option key={name} value={name}>
              {name}
            </option>
          ))}
        </select>
      </label>

      <Button type="submit">
        Usta Ara
      </Button>
    </form>
  )
}
