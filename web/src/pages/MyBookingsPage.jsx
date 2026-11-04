import { CalendarPlus, Star, XCircle } from 'lucide-react'
import { useState } from 'react'
import BookingCard from '../components/booking/BookingCard'
import ReviewForm from '../components/booking/ReviewForm'
import Button from '../components/ui/Button'
import { EmptyState, ErrorState, LoadingState } from '../components/ui/StatusState'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import { useAsync } from '../hooks/useAsync'
import { cancelBooking, fetchMyBookings } from '../services/bookingService'
import { isFuture } from '../utils/format'
import { PATHS } from '../utils/paths'
import '../components/booking/booking.css'
import './pages.css'
import './admin.css'

const CANCELLABLE = ['PENDING', 'CONFIRMED']

/** Müşterinin kendi randevuları (backend yalnızca oturumdaki müşterinin kayıtlarını döner). */
export default function MyBookingsPage() {
  const { user } = useAuth()
  const toast = useToast()
  const { data, loading, error, reload } = useAsync(() => fetchMyBookings({ size: 50 }), [])
  const [reviewingId, setReviewingId] = useState(null)
  const [busyId, setBusyId] = useState(null)

  const handleCancel = async (booking) => {
    if (!window.confirm('Bu randevuyu iptal etmek istediğine emin misin?')) return
    setBusyId(booking.id)
    try {
      await cancelBooking(booking.id)
      toast.success('Randevu iptal edildi.')
      reload()
    } catch (apiError) {
      toast.error(apiError.message)
    } finally {
      setBusyId(null)
    }
  }

  return (
    <main className="page">
      <section className="page-hero page-hero--compact">
        <div className="container">
          <h1>Randevularım</h1>
          <p>Merhaba {user.firstName}, oluşturduğun tüm randevuları ve durumlarını buradan takip edebilirsin.</p>
        </div>
      </section>

      <section className="section">
        <div className="container dashboard">
          {loading && <LoadingState label="Randevular yükleniyor…" />}
          {error && <ErrorState error={error} onRetry={reload} />}
          {data && data.content.length === 0 && (
            <EmptyState
              title="Henüz randevun yok"
              description="Bir kategori seç, ustanı bul ve ilk randevunu oluştur."
              action={
                <Button to={PATHS.providers} size="sm">
                  <CalendarPlus size={16} aria-hidden="true" /> Usta bul
                </Button>
              }
            />
          )}
          {data && data.content.length > 0 && (
            <div className="booking-list">
              {data.content.map((booking) => {
                const canCancel = CANCELLABLE.includes(booking.status) && isFuture(booking.scheduledAt)
                const canReview = booking.status === 'COMPLETED' && !booking.reviewed
                return (
                  <BookingCard key={booking.id} booking={booking} perspective="customer">
                    {reviewingId === booking.id ? (
                      <ReviewForm
                        bookingId={booking.id}
                        onCancel={() => setReviewingId(null)}
                        onDone={() => {
                          setReviewingId(null)
                          reload()
                        }}
                      />
                    ) : (
                      (canCancel || canReview || booking.reviewed) && (
                        <>
                          {canReview && (
                            <Button size="sm" onClick={() => setReviewingId(booking.id)}>
                              <Star size={16} aria-hidden="true" /> Ustayı değerlendir
                            </Button>
                          )}
                          {booking.reviewed && <span className="muted">Bu randevuyu değerlendirdin. Teşekkürler!</span>}
                          {canCancel && (
                            <Button variant="secondary" size="sm" disabled={busyId === booking.id} onClick={() => handleCancel(booking)}>
                              <XCircle size={16} aria-hidden="true" /> Randevuyu iptal et
                            </Button>
                          )}
                        </>
                      )
                    )}
                  </BookingCard>
                )
              })}
            </div>
          )}
        </div>
      </section>
    </main>
  )
}
