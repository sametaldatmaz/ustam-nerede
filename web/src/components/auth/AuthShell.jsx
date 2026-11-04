import { CalendarCheck, ShieldCheck, UserRoundSearch } from 'lucide-react'
import { unsplash } from '../../utils/images'
import SmartImage from '../ui/SmartImage'
import './auth.css'

const POINTS = [
  { icon: UserRoundSearch, text: 'Ustaları profillerinden tanı, kendin seç' },
  { icon: CalendarCheck, text: 'Teklif beklemeden doğrudan randevu oluştur' },
  { icon: ShieldCheck, text: 'Randevularını tek yerden takip et' },
]

/** Giriş ve kayıt sayfalarının ortak iki sütunlu iskeleti. */
export default function AuthShell({ title, subtitle, children }) {
  return (
    <main className="page auth">
      <div className="container auth__inner">
        <aside className="auth__aside">
          <SmartImage
            className="auth__photo"
            src={unsplash('1749532125405-70950966b0e5', { width: 900, height: 1100 })}
            alt=""
          />
          <div className="auth__aside-content">
            <h2>Doğru usta, doğru zamanda.</h2>
            <ul>
              {POINTS.map(({ icon: Icon, text }) => (
                <li key={text}>
                  <Icon size={18} aria-hidden="true" /> {text}
                </li>
              ))}
            </ul>
          </div>
        </aside>

        <section className="auth__panel">
          <h1>{title}</h1>
          {subtitle && <p className="auth__subtitle">{subtitle}</p>}
          {children}
        </section>
      </div>
    </main>
  )
}
