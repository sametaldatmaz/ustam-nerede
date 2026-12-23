import { Link } from 'react-router-dom'
import { PATHS } from '../../utils/paths'
import './layout.css'

const CURRENT_YEAR = new Date().getFullYear()

const LINKS = [
  { label: 'Hakkımızda', to: PATHS.about },
  { label: 'İletişim', to: PATHS.contact },
  { label: 'Kullanım Koşulları', to: PATHS.terms },
  { label: 'Gizlilik Politikası', to: PATHS.privacy },
]

export default function Footer() {
  return (
    <footer className="footer">
      <div className="container footer__inner">
        <span>© {CURRENT_YEAR} Ustam Nerede?</span>
        <ul className="footer__links">
          {LINKS.map((link) => (
            <li key={link.label}>
              <Link to={link.to}>{link.label}</Link>
            </li>
          ))}
        </ul>
      </div>
    </footer>
  )
}
