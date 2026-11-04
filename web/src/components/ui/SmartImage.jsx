import { useState } from 'react'
import './ui.css'

/**
 * Tembel yüklenen, yüklenince yumuşakça beliren görsel.
 * Görsel yüklenemezse (internet yok, adres hatalı) "fallback" içeriği gösterilir.
 */
export default function SmartImage({ src, alt, className = '', fallback = null, eager = false }) {
  const [status, setStatus] = useState(src ? 'loading' : 'error')

  if (status === 'error') {
    return <div className={`smart-image smart-image--fallback ${className}`}>{fallback}</div>
  }

  return (
    <div className={`smart-image ${status === 'loaded' ? 'is-loaded' : ''} ${className}`}>
      <img
        src={src}
        alt={alt}
        loading={eager ? 'eager' : 'lazy'}
        decoding="async"
        onLoad={() => setStatus('loaded')}
        onError={() => setStatus('error')}
      />
    </div>
  )
}
