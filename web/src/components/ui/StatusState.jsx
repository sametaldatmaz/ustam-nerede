import { LoaderCircle, RefreshCw, SearchX, TriangleAlert } from 'lucide-react'
import Button from './Button'
import './ui.css'

export function LoadingState({ label = 'Yükleniyor…' }) {
  return (
    <div className="status-state" role="status">
      <LoaderCircle size={28} className="status-state__spinner" aria-hidden="true" />
      <p>{label}</p>
    </div>
  )
}

export function ErrorState({ error, onRetry }) {
  return (
    <div className="status-state status-state--error" role="alert">
      <TriangleAlert size={28} aria-hidden="true" />
      <p>{error?.message ?? 'Bir hata oluştu.'}</p>
      {onRetry && (
        <Button variant="secondary" size="sm" onClick={onRetry}>
          <RefreshCw size={16} aria-hidden="true" /> Tekrar dene
        </Button>
      )}
    </div>
  )
}

export function EmptyState({ title, description, action }) {
  return (
    <div className="status-state">
      <SearchX size={32} aria-hidden="true" />
      <h3>{title}</h3>
      {description && <p>{description}</p>}
      {action}
    </div>
  )
}
