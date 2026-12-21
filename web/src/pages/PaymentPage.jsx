import { ArrowLeft, ExternalLink, LockKeyhole } from 'lucide-react'
import { useEffect, useRef, useState } from 'react'
import { Link, useParams, useSearchParams } from 'react-router-dom'
import Alert from '../components/form/Alert'
import PaymentSummary from '../components/payment/PaymentSummary'
import { ErrorState, LoadingState } from '../components/ui/StatusState'
import { useAsync } from '../hooks/useAsync'
import { fetchBooking } from '../services/bookingService'
import { startCheckout } from '../services/paymentService'
import { formatDateTime, formatMoney } from '../utils/format'
import { PATHS } from '../utils/paths'
import '../components/payment/payment.css'
import './pages.css'

/**
 * Ödeme sayfası (ders sunumundaki odeme.html). Backend iyzico'dan ödeme formunu alır,
 * form bu sayfaya gömülür. Kart bilgisi doğrudan iyzico'ya gider; bu siteye hiç uğramaz.
 * Ödeme bitince iyzico tarayıcıyı /api/payments/callback/... adresine, oradan /odeme-sonuc sayfasına gönderir.
 */
export default function PaymentPage() {
  const { bookingId } = useParams()
  const [params] = useSearchParams()
  const type = params.get('tur') === 'kalan' ? 'remaining' : 'deposit'
  const booking = useAsync(() => fetchBooking(bookingId), [bookingId])
  const [checkout, setCheckout] = useState(null)
  const [error, setError] = useState(null)
  const started = useRef(false)
  const formRef = useRef(null)

  // Ödeme formu bir kez başlatılır (React geliştirme modunda efektler iki kez çalışabilir).
  useEffect(() => {
    if (started.current) return
    started.current = true
    startCheckout(bookingId, type).then(setCheckout).catch(setError)
  }, [bookingId, type])

  // iyzico'nun döndürdüğü <script> bu sayfaya eklenir; script formu #iyzipay-checkout-form içine çizer.
  useEffect(() => {
    if (!checkout?.checkoutFormContent || !formRef.current) return
    window.iyziInit = undefined // Aynı oturumda ikinci ödeme için iyzico'nun eski durumunu temizle.
    const template = document.createElement('template')
    template.innerHTML = checkout.checkoutFormContent
    const added = []
    template.content.querySelectorAll('script').forEach((source) => {
      const script = document.createElement('script')
      if (source.src) script.src = source.src
      script.text = source.textContent
      document.body.appendChild(script)
      added.push(script)
    })
    return () => added.forEach((script) => script.remove())
  }, [checkout])

  const title = type === 'deposit' ? 'Kapora ödemesi' : 'Kalan tutar ödemesi'

  return (
    <main className="page">
      <section className="page-hero page-hero--compact">
        <div className="container">
          <Link to={PATHS.myBookings} className="back-link">
            <ArrowLeft size={16} aria-hidden="true" /> Randevularıma dön
          </Link>
          <h1>{title}</h1>
          <p>Ödemen iyzico güvencesiyle alınır. Kart bilgilerin Ustam Nerede'ye iletilmez.</p>
        </div>
      </section>

      <section className="section">
        <div className="container checkout">
          <aside className="checkout__summary">
            <h2>Sipariş özeti</h2>
            {booking.loading && <LoadingState label="Randevu yükleniyor…" />}
            {booking.error && <ErrorState error={booking.error} onRetry={booking.reload} />}
            {booking.data && (
              <>
                <p className="checkout__text">
                  Randevu #{booking.data.id} · {booking.data.category.name}
                  <br />
                  {booking.data.provider.fullName} · {formatDateTime(booking.data.scheduledAt)}
                </p>
                <PaymentSummary payment={booking.data.payment} />
              </>
            )}
            {checkout && (
              <div>
                <span className="checkout__text">Ödenecek tutar</span>
                <div className="checkout__amount">{formatMoney(checkout.amount)}</div>
              </div>
            )}
            {type === 'deposit' && (
              <p className="checkout__text">
                Formdaki <strong>"kartımı sakla"</strong> seçeneğini işaretlersen, iş bitiminde kalan tutar bu karttan alınır;
                kartı yeniden girmen gerekmez.
              </p>
            )}
            <p className="checkout__sandbox">
              <LockKeyhole size={14} aria-hidden="true" /> Test ortamı (iyzico Sandbox): gerçek para çekilmez. Test kartı:
              5528 7900 0000 0008, son kullanma ileri bir tarih, CVC 123.
            </p>
          </aside>

          <div className="checkout__form">
            {!checkout && !error && <LoadingState label="Ödeme formu hazırlanıyor…" />}
            {error && (
              <Alert type="error" title="Ödeme formu açılamadı">
                {error.message}
              </Alert>
            )}
            {checkout && (
              <>
                <div id="iyzipay-checkout-form" className="responsive" ref={formRef} />
                {checkout.paymentPageUrl && (
                  <p className="checkout__text">
                    Form görünmüyorsa{' '}
                    <a href={checkout.paymentPageUrl}>
                      iyzico ödeme sayfasında devam et <ExternalLink size={13} aria-hidden="true" />
                    </a>
                    .
                  </p>
                )}
              </>
            )}
          </div>
        </div>
      </section>
    </main>
  )
}
