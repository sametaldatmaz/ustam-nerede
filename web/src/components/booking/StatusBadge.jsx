import { BOOKING_STATUS } from '../../utils/format'
import './booking.css'

/** Randevu durumu rozeti; durumlar backend BookingStatus ile aynı. */
export default function StatusBadge({ status }) {
  const { label, tone } = BOOKING_STATUS[status] ?? { label: status, tone: 'muted' }
  return <span className={`status-badge status-badge--${tone}`}>{label}</span>
}
