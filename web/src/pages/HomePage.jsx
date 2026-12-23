import CategoriesSection from '../components/home/CategoriesSection'
import FeaturedProvidersSection from '../components/home/FeaturedProvidersSection'
import HowItWorksSection from '../components/home/HowItWorksSection'
import ServiceSearchForm from '../components/search/ServiceSearchForm'
import { useAsync } from '../hooks/useAsync'
import { fetchCategories } from '../services/categoryService'
import '../components/home/home.css'

export default function HomePage() {
  const categoriesState = useAsync(() => fetchCategories(), [])

  return (
    <main className="page">
      <div className="container section">
        <h1 className="home__title">Ustam Nerede?</h1>
        <ServiceSearchForm categories={categoriesState.data ?? []} />
        <CategoriesSection state={categoriesState} />
        <FeaturedProvidersSection />
        <HowItWorksSection />
      </div>
    </main>
  )
}
