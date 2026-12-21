import { CheckCircle2, XCircle } from 'lucide-react'
import { useSearchParams } from 'react-router-dom'
import Button from '../components/ui/Button'
import { useAuth } from '../context/AuthContext'
import { PATHS, paymentPath } from '../utils/paths'
import '../components/payment/payment.css'
import './pages.css'

/**
 * iyzico ödemesinden sonra açılan sayfa. Sonuç backend'de iyzico'dan doğrulandıktan sonra buraya gelinir;
 * adresteki bilgi yalnızca mesajı seçmek içindir. Mobil uygulamadan ödeyenler buradan uygulamaya döner.
 */
export default function PaymentResultPage() {
  const [params] = useSearchParams()
  const { user } = useAuth()
  const ok = params.get('durum') === 'basarili'
  const bookingId = params.get('randevu')
  const isDeposit = params.get('tur') !== 'kalan'
  const message = params.get('mesaj')

  return (
    <main className="page">
      <section className="section">
        <div className="container">
          <div className="result-card" role="status">
            {ok ? (
              <CheckCircle2 size={64} className="result-card__icon--ok" aria-hidden="true" />
            ) : (
              <XCircle size={64} className="result-card__icon--fail" aria-hidden="true" />
            )}
            <h1>{ok ? 'Ödeme alındı' : 'Ödeme tamamlanamadı'}</h1>
            <p>
              {ok
                ? isDeposit
                  ? `Randevu #${bookingId} için kapora ödendi. Talebin ustaya iletildi; usta onayladığında haber vereceğiz.`
                  : `Randevu #${bookingId} için ödeme tamamlandı. Teşekkür ederiz!`
                : message || 'Kartından para çekilmedi. Bilgileri kontrol edip tekrar deneyebilirsin.'}
            </p>
            {!user && <p>Mobil uygulamadan ödediysen uygulamaya geri dönebilirsin; randevun orada güncellenmiş olacak.</p>}
            <div className="result-card__actions">
              {!ok && bookingId && user && (
                <Button to={paymentPath(bookingId, isDeposit ? 'deposit' : 'remaining')}>Tekrar dene</Button>
              )}
              <Button to={PATHS.myBookings} variant={ok ? 'primary' : 'secondary'}>
                Randevularıma git
              </Button>
            </div>
          </div>
        </div>
      </section>
    </main>
  )
}
