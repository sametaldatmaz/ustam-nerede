import { CalendarPlus, CheckCircle2, CreditCard, MessageSquareWarning, Star, XCircle } from 'lucide-react'
import { useState } from 'react'
import BookingCard from '../components/booking/BookingCard'
import ReviewForm from '../components/booking/ReviewForm'
import Button from '../components/ui/Button'
import { EmptyState, ErrorState, LoadingState } from '../components/ui/StatusState'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import { useAsync } from '../hooks/useAsync'
import { cancelBooking, fetchMyBookings } from '../services/bookingService'
import { approvePrice, disputePrice } from '../services/paymentService'
import { formatMoney } from '../utils/format'
import { isFuture } from '../utils/format'
import { PATHS, paymentPath } from '../utils/paths'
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
  const [disputingId, setDisputingId] = useState(null)
  const [disputeReason, setDisputeReason] = useState('')

  const runPaymentAction = async (booking, action, successMessage) => {
    setBusyId(booking.id)
    try {
      const updated = await action()
      if (updated?.payment?.status === 'CHARGE_FAILED') toast.error(updated.payment.note ?? 'Ödeme alınamadı.')
      else toast.success(successMessage)
      setDisputingId(null)
      setDisputeReason('')
      reload()
    } catch (apiError) {
      toast.error(apiError.message)
    } finally {
      setBusyId(null)
    }
  }

  const handleApprove = (booking) => {
    const amount = formatMoney(booking.payment.remainingAmount)
    if (!window.confirm(`Ustanın girdiği ücreti onaylıyor musun? Kalan ${amount} kayıtlı kartından çekilecek.`)) return
    runPaymentAction(booking, () => approvePrice(booking.id), 'Ödeme alındı. Teşekkürler!')
  }

  const handleDispute = (booking) => {
    if (disputeReason.trim().length < 5) {
      toast.error('İtiraz sebebini en az 5 karakterle yaz.')
      return
    }
    runPaymentAction(booking, () => disputePrice(booking.id, disputeReason.trim()), 'İtirazın yöneticiye iletildi. Otomatik çekim durduruldu.')
  }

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
                const paymentStatus = booking.payment?.status
                const needsDeposit = paymentStatus === 'DEPOSIT_PENDING' && CANCELLABLE.includes(booking.status)
                const awaitingApproval = paymentStatus === 'AWAITING_APPROVAL'
                const chargeFailed = paymentStatus === 'CHARGE_FAILED'
                const busy = busyId === booking.id
                const paymentActions = (needsDeposit || awaitingApproval || chargeFailed) && (
                  <>
                    {needsDeposit && (
                      <Button size="sm" to={paymentPath(booking.id, 'deposit')}>
                        <CreditCard size={16} aria-hidden="true" /> Kaporayı öde ({formatMoney(booking.payment.depositAmount)})
                      </Button>
                    )}
                    {awaitingApproval && (
                      <>
                        <Button size="sm" disabled={busy} onClick={() => handleApprove(booking)}>
                          <CheckCircle2 size={16} aria-hidden="true" /> Onayla ve öde ({formatMoney(booking.payment.remainingAmount)})
                        </Button>
                        <Button size="sm" variant="secondary" disabled={busy} onClick={() => setDisputingId(disputingId === booking.id ? null : booking.id)}>
                          <MessageSquareWarning size={16} aria-hidden="true" /> İtiraz et
                        </Button>
                      </>
                    )}
                    {chargeFailed && (
                      <Button size="sm" to={paymentPath(booking.id, 'remaining')}>
                        <CreditCard size={16} aria-hidden="true" /> Kalan tutarı öde ({formatMoney(booking.payment.remainingAmount)})
                      </Button>
                    )}
                    {disputingId === booking.id && (
                      <div className="inline-panel">
                        <h4>Ücrete itiraz</h4>
                        <textarea
                          className="field__control"
                          rows={3}
                          maxLength={500}
                          aria-label="İtiraz sebebi"
                          placeholder="Örn. Telefonda 500 TL denmişti, malzeme kullanılmadı."
                          value={disputeReason}
                          onChange={(event) => setDisputeReason(event.target.value)}
                        />
                        <div className="inline-panel__actions">
                          <Button size="sm" disabled={busy} onClick={() => handleDispute(booking)}>
                            İtirazı gönder
                          </Button>
                          <Button size="sm" variant="ghost" onClick={() => setDisputingId(null)}>
                            Vazgeç
                          </Button>
                        </div>
                      </div>
                    )}
                  </>
                )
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
                      (canCancel || canReview || booking.reviewed || paymentActions) && (
                        <>
                          {paymentActions}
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
