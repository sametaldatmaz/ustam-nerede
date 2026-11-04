import { CalendarDays, LayoutDashboard, LogOut, Menu, ShieldCheck, X } from 'lucide-react'
import { useEffect, useState } from 'react'
import { NavLink, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import { PATHS, homePathFor } from '../../utils/paths'
import Button from '../ui/Button'
import Logo from '../ui/Logo'
import './layout.css'

const NAV_ITEMS = [
  { label: 'Ana Sayfa', to: PATHS.home, end: true },
  { label: 'Kategoriler', to: PATHS.categories },
  { label: 'Ustalar', to: PATHS.providers },
  { label: 'Nasıl Çalışır?', to: PATHS.howItWorks, hash: '#nasil-calisir' },
  { label: 'Hakkımızda', to: PATHS.about },
]

// Giriş yapan kullanıcının rolüne göre panel bağlantısı.
const PANEL_LINKS = {
  CUSTOMER: { label: 'Randevularım', icon: CalendarDays },
  PROVIDER: { label: 'Usta Paneli', icon: LayoutDashboard },
  ADMIN: { label: 'Yönetim Paneli', icon: ShieldCheck },
}

export default function Navbar() {
  const location = useLocation()
  const navigate = useNavigate()
  const toast = useToast()
  const { isAuthenticated, user, logout } = useAuth()
  const [scrolled, setScrolled] = useState(false)
  const [openPath, setOpenPath] = useState(null)

  // Menü yalnızca açıldığı sayfada açık kalır; sayfa değişince kendiliğinden kapanır.
  const menuOpen = openPath === location.pathname + location.hash
  const closeMenu = () => setOpenPath(null)
  const toggleMenu = () => setOpenPath(menuOpen ? null : location.pathname + location.hash)

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 12)
    onScroll()
    window.addEventListener('scroll', onScroll, { passive: true })
    return () => window.removeEventListener('scroll', onScroll)
  }, [])

  useEffect(() => {
    if (!menuOpen) return undefined
    const onKey = (event) => event.key === 'Escape' && setOpenPath(null)
    document.addEventListener('keydown', onKey)
    document.body.style.overflow = 'hidden'
    return () => {
      document.removeEventListener('keydown', onKey)
      document.body.style.overflow = ''
    }
  }, [menuOpen])

  // Ana sayfanın en üstünde menü koyu hero'nun üzerinde şeffaf durur.
  const transparent = location.pathname === PATHS.home && !scrolled && !menuOpen

  const panel = isAuthenticated ? PANEL_LINKS[user.role] : null
  const PanelIcon = panel?.icon

  const handleLogout = () => {
    closeMenu()
    // Önce korumalı sayfadan çık. Router sayfa değişimini düşük öncelikli (transition) uygular;
    // flushSync olmadan oturum önce kapanır ve korumalı sayfa kullanıcıyı giriş ekranına atar.
    navigate(PATHS.home, { flushSync: true })
    logout()
    toast.success('Çıkış yaptın. Görüşmek üzere!')
  }

  const isActive = (item, routerActive) => {
    if (item.hash) return location.pathname === PATHS.home && location.hash === item.hash
    if (item.end) return routerActive && !location.hash
    return routerActive
  }

  return (
    <header className={`navbar ${transparent ? 'navbar--transparent' : 'navbar--solid'}`}>
      <div className="container navbar__inner">
        <Logo inverted={transparent} />

        <nav className={`navbar__nav ${menuOpen ? 'is-open' : ''}`} aria-label="Ana menü">
          <ul className="navbar__links">
            {NAV_ITEMS.map((item) => (
              <li key={item.label}>
                <NavLink
                  to={item.to}
                  end={item.end}
                  onClick={closeMenu}
                  className={({ isActive: routerActive }) => `navbar__link ${isActive(item, routerActive) ? 'is-active' : ''}`}
                >
                  {item.label}
                </NavLink>
              </li>
            ))}
          </ul>
          <div className="navbar__actions">
            {isAuthenticated ? (
              <>
                <Button to={homePathFor(user)} size="sm" onClick={closeMenu}>
                  <PanelIcon size={16} aria-hidden="true" /> {panel.label}
                </Button>
                <Button variant={transparent ? 'light' : 'ghost'} size="sm" onClick={handleLogout} title={`${user.firstName} ${user.lastName}`}>
                  <LogOut size={16} aria-hidden="true" /> Çıkış
                </Button>
              </>
            ) : (
              <>
                <Button to={PATHS.login} variant={transparent ? 'light' : 'ghost'} size="sm" onClick={closeMenu}>
                  Giriş Yap
                </Button>
                <Button to={PATHS.register} size="sm" onClick={closeMenu}>
                  Üye Ol
                </Button>
              </>
            )}
          </div>
        </nav>

        <button
          type="button"
          className="navbar__toggle"
          aria-label={menuOpen ? 'Menüyü kapat' : 'Menüyü aç'}
          aria-expanded={menuOpen}
          onClick={toggleMenu}
        >
          {menuOpen ? <X size={24} /> : <Menu size={24} />}
        </button>
      </div>
    </header>
  )
}
