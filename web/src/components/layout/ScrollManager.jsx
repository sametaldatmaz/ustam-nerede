import { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

/**
 * Sayfa değişince en üste kaydırır; adreste #bölüm varsa o bölüme yumuşakça gider
 * (örn. menüdeki "Nasıl Çalışır?" bağlantısı /#nasil-calisir).
 */
export default function ScrollManager() {
  const { pathname, hash } = useLocation()

  useEffect(() => {
    if (!hash) {
      window.scrollTo({ top: 0, behavior: 'instant' })
      return undefined
    }
    // Bölüm, sayfa içeriği çizildikten sonra bulunabilir.
    const timer = window.setTimeout(() => {
      document.getElementById(hash.slice(1))?.scrollIntoView({ behavior: 'smooth', block: 'start' })
    }, 60)
    return () => window.clearTimeout(timer)
  }, [pathname, hash])

  return null
}
