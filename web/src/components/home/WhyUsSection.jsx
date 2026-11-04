import { CalendarClock, CalendarPlus, MousePointerClick, Search, UserRoundCheck } from 'lucide-react'
import { unsplash } from '../../utils/images'
import SectionHeading from '../ui/SectionHeading'
import SmartImage from '../ui/SmartImage'
import './home.css'

const REASONS = [
  { icon: Search, title: 'Kolay usta bulma', text: 'Kategori ve konuma göre saniyeler içinde listele.' },
  { icon: UserRoundCheck, title: 'Usta profillerini inceleme', text: 'Deneyim, uzmanlık alanı ve yorumları tek sayfada gör.' },
  { icon: CalendarPlus, title: 'Doğrudan randevu', text: 'Seçtiğin ustadan aracı olmadan randevu oluştur.' },
  { icon: MousePointerClick, title: 'Kullanıcı dostu deneyim', text: 'Sade arayüz, her cihazda rahat kullanım.' },
  { icon: CalendarClock, title: 'Düzenli randevu takibi', text: 'Randevularının durumunu tek ekrandan izle.' },
]

export default function WhyUsSection() {
  return (
    <section className="section section--soft why">
      <div className="container why__inner">
        <div className="why__visual">
          <SmartImage
            className="why__photo"
            src={unsplash('1676210134190-3f2c0d5cf58d', { width: 760, height: 860 })}
            alt="Bir ustanın tesisat üzerinde çalıştığı temsili görsel"
          />
          <div className="why__card">
            <strong>Teklif yok, beklemek yok.</strong>
            <span>Ustanı seç, randevunu oluştur.</span>
          </div>
        </div>

        <div>
          <SectionHeading
            align="left"
            eyebrow="Neden Ustam Nerede?"
            title="Usta bulmanın en sade yolu"
            description="Doğru ustayı bulmak için onlarca telefon açmana gerek yok."
          />
          <ul className="why__list">
            {REASONS.map(({ icon: Icon, title, text }) => (
              <li key={title}>
                <span className="why__icon">
                  <Icon size={22} aria-hidden="true" />
                </span>
                <div>
                  <h3>{title}</h3>
                  <p>{text}</p>
                </div>
              </li>
            ))}
          </ul>
        </div>
      </div>
    </section>
  )
}
