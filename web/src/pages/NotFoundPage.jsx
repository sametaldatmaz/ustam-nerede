import { Home, Search } from 'lucide-react'
import Button from '../components/ui/Button'
import { PATHS } from '../utils/paths'
import './pages.css'

export default function NotFoundPage() {
  return (
    <main className="page not-found">
      <div className="container not-found__inner">
        <span className="not-found__code">404</span>
        <h1>Aradığın sayfayı bulamadık</h1>
        <p>Sayfa taşınmış veya hiç var olmamış olabilir. Ama ustanı bulmana yardım edebiliriz.</p>
        <div className="not-found__actions">
          <Button to={PATHS.home} variant="secondary">
            <Home size={18} aria-hidden="true" /> Ana sayfa
          </Button>
          <Button to={PATHS.providers}>
            <Search size={18} aria-hidden="true" /> Usta ara
          </Button>
        </div>
      </div>
    </main>
  )
}
