import { CircleCheck, Info, TriangleAlert } from 'lucide-react'
import './form.css'

const ICONS = { success: CircleCheck, error: TriangleAlert, warning: Info, info: Info }

export default function Alert({ type = 'info', title, children }) {
  const Icon = ICONS[type]
  return (
    <div className={`alert alert--${type}`} role={type === 'error' ? 'alert' : 'status'}>
      <Icon size={20} aria-hidden="true" />
      <div>
        {title && <strong>{title}</strong>}
        {children && <div className="alert__body">{children}</div>}
      </div>
    </div>
  )
}
