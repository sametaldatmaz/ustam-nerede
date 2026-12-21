import { CalendarDays, Clock, LayoutGrid, MapPin, Phone, UserRound } from 'lucide-react'
import { Link } from 'react-router-dom'
import { formatDate, formatTime } from '../../utils/format'
import { providerDetailPath } from '../../utils/paths'
import PaymentSummary from '../payment/PaymentSummary'
import StatusBadge from './StatusBadge'
import './booking.css'

/**
 * Randevu kartı. perspective: 'customer' karşı tarafı usta olarak, 'provider' ve 'admin'
 * müşteri olarak gösterir. Telefon ve açık adres backend tarafından gerektiğinde gizlenir (null).
 */
export default function BookingCard({ booking, perspective = 'customer', children }) {
  const counterpart = perspective === 'customer' ? booking.provider : booking.customer
  const { address } = booking

  return (
    <article className="booking-card">
      <header className="booking-card__head">
        <div>
          <span className="booking-card__ref">Randevu #{booking.id}</span>
          <h3>
            {perspective === 'customer' ? (
              <Link to={providerDetailPath(booking.provider.id)}>{counterpart.fullName}</Link>
            ) : (
              counterpart.fullName
            )}
          </h3>
          {perspective === 'admin' && <span className="booking-card__sub">Usta: {booking.provider.fullName}</span>}
        </div>
        <StatusBadge status={booking.status} />
      </header>

      <dl className="booking-card__facts">
        <div>
          <dt>
            <LayoutGrid size={15} aria-hidden="true" /> Hizmet
          </dt>
          <dd>{booking.category.name}</dd>
        </div>
        <div>
          <dt>
            <CalendarDays size={15} aria-hidden="true" /> Tarih
          </dt>
          <dd>{formatDate(booking.scheduledAt)}</dd>
        </div>
        <div>
          <dt>
            <Clock size={15} aria-hidden="true" /> Saat
          </dt>
          <dd>{formatTime(booking.scheduledAt)}</dd>
        </div>
        <div>
          <dt>
            <MapPin size={15} aria-hidden="true" /> Adres
          </dt>
          <dd>
            {address.addressLine ? `${address.addressLine}, ` : ''}
            {address.district} / {address.city}
            {!address.addressLine && <small className="booking-card__hint"> (açık adres onaydan sonra görünür)</small>}
          </dd>
        </div>
        {counterpart.phone && (
          <div>
            <dt>
              <Phone size={15} aria-hidden="true" /> Telefon
            </dt>
            <dd>
              <a href={`tel:${counterpart.phone}`}>{counterpart.phone}</a>
            </dd>
          </div>
        )}
        {perspective !== 'customer' && !counterpart.phone && (
          <div>
            <dt>
              <UserRound size={15} aria-hidden="true" /> İletişim
            </dt>
            <dd className="booking-card__hint">Telefon onaydan sonra görünür</dd>
          </div>
        )}
      </dl>

      <p className="booking-card__desc">{booking.description}</p>
      {booking.cancelReason && <p className="booking-card__reason">Not: {booking.cancelReason}</p>}

      <PaymentSummary payment={booking.payment} perspective={perspective} />

      {children && <footer className="booking-card__actions">{children}</footer>}
    </article>
  )
}
