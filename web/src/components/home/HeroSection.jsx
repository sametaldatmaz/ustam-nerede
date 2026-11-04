import { CalendarCheck, ShieldCheck, Star, UserRoundSearch } from 'lucide-react'
import { unsplash } from '../../utils/images'
import ServiceSearchForm from '../search/ServiceSearchForm'
import SmartImage from '../ui/SmartImage'
import './home.css'

// Ürünün gerçek işleyişini anlatan güven maddeleri (uydurma istatistik yok).
const TRUST_POINTS = [
  { icon: ShieldCheck, text: 'Yönetici onaylı usta profilleri' },
  { icon: UserRoundSearch, text: 'Ustanı kendin seç' },
  { icon: CalendarCheck, text: 'Teklif beklemeden doğrudan randevu' },
]

export default function HeroSection({ categories }) {
  return (
    <section className="hero">
      <div className="hero__glow" aria-hidden="true" />
      <div className="container hero__inner">
        <div className="hero__content">
          <span className="hero__eyebrow">Ev ve iş yeri hizmetlerinde yeni dönem</span>
          <h1>
            İhtiyacın Olan Usta, <span>Bir Tık Uzağında!</span>
          </h1>
          <p className="hero__lead">
            Eviniz ve iş yeriniz için güvenilir ustaları keşfedin. İhtiyacınıza uygun uzmanı bulun, profilini inceleyin ve
            doğrudan randevunuzu oluşturun.
          </p>

          <ServiceSearchForm categories={categories} />

          <ul className="hero__trust">
            {TRUST_POINTS.map(({ icon: Icon, text }) => (
              <li key={text}>
                <Icon size={18} aria-hidden="true" /> {text}
              </li>
            ))}
          </ul>
        </div>

        <div className="hero__visual" aria-hidden="true">
          <SmartImage
            eager
            className="hero__photo hero__photo--main"
            src={unsplash('1621905252507-b35492cc74b4', { width: 760, height: 940 })}
            alt=""
          />
          <SmartImage
            eager
            className="hero__photo hero__photo--top"
            src={unsplash('1659930087003-2d64e33181f7', { width: 420, height: 320 })}
            alt=""
          />
          <SmartImage
            eager
            className="hero__photo hero__photo--bottom"
            src={unsplash('1758273238415-01ec03d9ef27', { width: 420, height: 320 })}
            alt=""
          />

          <div className="hero__float hero__float--booking">
            <span className="hero__float-icon">
              <CalendarCheck size={20} />
            </span>
            <div>
              <strong>Randevu oluşturuldu</strong>
              <small>Seçtiğin ustayla, seçtiğin saatte</small>
            </div>
          </div>
          <div className="hero__float hero__float--rating">
            <Star size={18} className="hero__float-star" />
            <div>
              <strong>Gerçek değerlendirmeler</strong>
              <small>Tamamlanan işlerden sonra</small>
            </div>
          </div>
        </div>
      </div>
    </section>
  )
}
