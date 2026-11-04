import { CalendarCheck, ListChecks, UserRoundSearch } from 'lucide-react'
import SectionHeading from '../ui/SectionHeading'
import './home.css'

// Platformun akışı: kategori seç -> ustanı seç -> doğrudan randevu. Teklif toplama yok.
const STEPS = [
  {
    icon: ListChecks,
    title: 'İhtiyacını Belirle',
    text: 'Hizmet kategorisini seç; istersen il ve ilçeye göre daralt.',
  },
  {
    icon: UserRoundSearch,
    title: 'Ustanı Bul',
    text: 'Ustaların profillerini, deneyimlerini ve yorumlarını incele, istediğini seç.',
  },
  {
    icon: CalendarCheck,
    title: 'Randevunu Oluştur',
    text: 'Seçtiğin ustadan, uygun tarih ve saat için doğrudan randevu al.',
  },
]

export default function HowItWorksSection() {
  return (
    <section className="section how" id="nasil-calisir">
      <div className="container">
        <SectionHeading
          eyebrow="Nasıl çalışır?"
          title="Üç adımda doğru usta kapında"
          description="Teklif toplamak, fiyat beklemek yok. Ustanı sen seçersin, randevunu doğrudan oluşturursun."
        />

        <ol className="how__steps">
          {STEPS.map(({ icon: Icon, title, text }, index) => (
            <li key={title} className="how__step">
              <span className="how__number">{String(index + 1).padStart(2, '0')}</span>
              <span className="how__icon">
                <Icon size={28} aria-hidden="true" />
              </span>
              <h3>{title}</h3>
              <p>{text}</p>
            </li>
          ))}
        </ol>
      </div>
    </section>
  )
}
