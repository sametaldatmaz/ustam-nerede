import { ArrowRight } from 'lucide-react'
import { PATHS } from '../../utils/paths'
import Button from '../ui/Button'
import './home.css'

export default function CtaSection() {
  return (
    <section className="section cta-section">
      <div className="container">
        <div className="cta">
          <div className="cta__pattern" aria-hidden="true" />
          <div className="cta__content">
            <h2>Aradığın ustayı bulmaya hazır mısın?</h2>
            <p>Kategorini seç, ustaları karşılaştır ve randevunu dakikalar içinde oluştur.</p>
          </div>
          <div className="cta__actions">
            <Button to={PATHS.providers} size="lg">
              Hemen Usta Bul <ArrowRight size={18} aria-hidden="true" />
            </Button>
            <Button to={PATHS.register} variant="light" size="lg">
              Ücretsiz Üye Ol
            </Button>
          </div>
        </div>
      </div>
    </section>
  )
}
