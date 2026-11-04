import CategoriesSection from '../components/home/CategoriesSection'
import CtaSection from '../components/home/CtaSection'
import FeaturedProvidersSection from '../components/home/FeaturedProvidersSection'
import HeroSection from '../components/home/HeroSection'
import HowItWorksSection from '../components/home/HowItWorksSection'
import WhyUsSection from '../components/home/WhyUsSection'
import { useAsync } from '../hooks/useAsync'
import { fetchCategories } from '../services/categoryService'

export default function HomePage() {
  // Kategoriler hem arama formunda hem kategori bölümünde kullanılır; bir kez yüklenir.
  const categoriesState = useAsync(() => fetchCategories(), [])

  return (
    <main className="home">
      <HeroSection categories={categoriesState.data ?? []} />
      <CategoriesSection state={categoriesState} />
      <FeaturedProvidersSection />
      <HowItWorksSection />
      <WhyUsSection />
      <CtaSection />
    </main>
  )
}
