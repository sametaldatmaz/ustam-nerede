import { ShieldX } from 'lucide-react'
import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { PATHS, homePathFor } from '../../utils/paths'
import Button from '../ui/Button'
import { LoadingState } from '../ui/StatusState'

/**
 * Korumalı sayfa: giriş yoksa giriş sayfasına (geri dönüş adresiyle) yönlendirir,
 * rol uymuyorsa yetki uyarısı gösterir. Asıl yetki denetimi backend'dedir; bu yalnızca arayüz koruması.
 */
export default function ProtectedRoute({ roles, children }) {
  const { status, user, hasRole } = useAuth()
  const location = useLocation()

  if (status === 'loading') {
    return (
      <main className="page container section">
        <LoadingState label="Oturum doğrulanıyor…" />
      </main>
    )
  }

  if (status !== 'authenticated') {
    const redirect = encodeURIComponent(location.pathname + location.search)
    return <Navigate to={`${PATHS.login}?yonlendir=${redirect}`} replace />
  }

  if (roles && !hasRole(...roles)) {
    return (
      <main className="page container section">
        <div className="status-state">
          <ShieldX size={32} aria-hidden="true" />
          <h3>Bu sayfaya erişim yetkiniz yok</h3>
          <p>Bu sayfa farklı bir hesap türü içindir.</p>
          <Button to={homePathFor(user)} variant="secondary" size="sm">
            Panelime dön
          </Button>
        </div>
      </main>
    )
  }

  return children
}
