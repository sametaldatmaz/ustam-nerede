import { Link } from 'react-router-dom'
import { PATHS } from '../../utils/paths'
import './ui.css'

/** Marka işareti: konum iğnesi içinde anahtar (usta + nerede). */
export function LogoMark({ size = 36 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 40 40" aria-hidden="true">
      <defs>
        <linearGradient id="um-pin" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0" stopColor="#2dd4bf" />
          <stop offset="1" stopColor="#0b9488" />
        </linearGradient>
      </defs>
      <path d="M20 2C12.3 2 6 8.1 6 15.7 6 26 20 38 20 38s14-12 14-22.3C34 8.1 27.7 2 20 2Z" fill="url(#um-pin)" />
      <circle cx="20" cy="15.5" r="8.6" fill="#0a1f3d" />
      <path
        d="M23.9 11.2a3.6 3.6 0 0 0-4.6 4.4l-4.1 4.1a1.3 1.3 0 0 0 1.8 1.8l4.1-4.1a3.6 3.6 0 0 0 4.4-4.6l-2 2-1.7-.4-.4-1.7 2-2Z"
        fill="#fff"
      />
    </svg>
  )
}

export default function Logo({ inverted = false }) {
  return (
    <Link to={PATHS.home} className={`logo ${inverted ? 'logo--inverted' : ''}`} aria-label="Ustam Nerede? ana sayfa">
      <LogoMark />
      <span className="logo__text">
        Ustam Nerede<span className="logo__q">?</span>
      </span>
    </Link>
  )
}
