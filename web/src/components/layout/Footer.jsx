import { Mail, MapPin, Phone } from 'lucide-react'
import { Link } from 'react-router-dom'
import { PATHS } from '../../utils/paths'
import Logo from '../ui/Logo'
import SocialIcons from './SocialIcons'
import './layout.css'

const CURRENT_YEAR = new Date().getFullYear()

const COLUMNS = [
  {
    title: 'Platform',
    links: [
      { label: 'Kategoriler', to: PATHS.categories },
      { label: 'Ustalar', to: PATHS.providers },
      { label: 'Nasıl Çalışır?', to: PATHS.howItWorks },
      { label: 'Üye Ol', to: PATHS.register },
    ],
  },
  {
    title: 'Kurumsal',
    links: [
      { label: 'Hakkımızda', to: PATHS.about },
      { label: 'İletişim', to: PATHS.contact },
      { label: 'Kullanım Koşulları', to: PATHS.terms },
      { label: 'Gizlilik Politikası', to: PATHS.privacy },
    ],
  },
]

export default function Footer() {
  return (
    <footer className="footer">
      <div className="container footer__grid">
        <div className="footer__brand">
          <Logo inverted />
          <p>
            İhtiyacınız olan hizmet için ustanızı kendiniz seçin, profilini inceleyin ve doğrudan randevu alın.
            Teklif beklemek yok.
          </p>
          <SocialIcons />
        </div>

        {COLUMNS.map((column) => (
          <div key={column.title}>
            <h3 className="footer__title">{column.title}</h3>
            <ul className="footer__links">
              {column.links.map((link) => (
                <li key={link.label}>
                  <Link to={link.to}>{link.label}</Link>
                </li>
              ))}
            </ul>
          </div>
        ))}

        <div>
          <h3 className="footer__title">Bize Ulaşın</h3>
          <ul className="footer__contact">
            <li>
              <MapPin size={16} aria-hidden="true" /> Türkiye geneli hizmet ağı
            </li>
            <li>
              <Mail size={16} aria-hidden="true" /> Destek kanalı yakında
            </li>
            <li>
              <Phone size={16} aria-hidden="true" /> Çağrı merkezi yakında
            </li>
          </ul>
        </div>
      </div>

      <div className="container footer__bottom">
        <small>© {CURRENT_YEAR} Ustam Nerede? Tüm hakları saklıdır.</small>
        <small>
          Görseller{' '}
          <a href="https://unsplash.com" target="_blank" rel="noreferrer">
            Unsplash
          </a>{' '}
          kaynaklı temsili fotoğraflardır.
        </small>
      </div>
    </footer>
  )
}
