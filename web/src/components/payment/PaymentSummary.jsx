import { CreditCard, Receipt } from 'lucide-react'
import { PAYMENT_STATUS, formatDateTime, formatMoney } from '../../utils/format'
import '../booking/booking.css'
import './payment.css'

/**
 * Randevunun ödeme özeti: kapora, ustanın girdiği ücret kalemleri, kalan tutar ve durum.
 * Ödeme altyapısı kapalıyken oluşturulan randevularda (NOT_REQUIRED) hiçbir şey göstermez.
 */
export default function PaymentSummary({ payment, perspective = 'customer' }) {
  if (!payment || payment.status === 'NOT_REQUIRED') return null
  const { label, tone } = PAYMENT_STATUS[payment.status] ?? { label: payment.status, tone: 'muted' }
  const hasItems = payment.items?.length > 0

  return (
    <section className="payment-summary" aria-label="Ödeme bilgisi">
      <header className="payment-summary__head">
        <span className="payment-summary__title">
          <Receipt size={16} aria-hidden="true" /> Ödeme
        </span>
        <span className={`status-badge status-badge--${tone}`}>{label}</span>
      </header>

      {hasItems && (
        <table className="price-table">
          <tbody>
            {payment.items.map((item, index) => (
              <tr key={index}>
                <td>{item.description}</td>
                <td className="price-table__amount">{formatMoney(item.amount)}</td>
              </tr>
            ))}
          </tbody>
          <tfoot>
            <tr>
              <th scope="row">Toplam</th>
              <td className="price-table__amount">{formatMoney(payment.totalAmount)}</td>
            </tr>
            <tr className="price-table__muted">
              <th scope="row">Ödenen kapora</th>
              <td className="price-table__amount">−{formatMoney(payment.depositAmount)}</td>
            </tr>
            <tr className="price-table__strong">
              <th scope="row">{payment.status === 'PAID' ? 'Tahsil edilen' : 'Kalan tutar'}</th>
              <td className="price-table__amount">{formatMoney(payment.remainingAmount)}</td>
            </tr>
          </tfoot>
        </table>
      )}

      {!hasItems && payment.depositAmount != null && (
        <p className="payment-summary__line">
          Kapora: <strong>{formatMoney(payment.depositAmount)}</strong>
          {payment.status === 'DEPOSIT_PENDING' && perspective === 'customer' && ' · Randevunun ustaya iletilmesi için kaporayı öde.'}
          {payment.status === 'DEPOSIT_PENDING' && perspective === 'provider' && ' · Müşterinin kaporayı ödemesi bekleniyor.'}
          {payment.status === 'DEPOSIT_PAID' && ' · İş bitince toplam ücretten düşülür.'}
        </p>
      )}

      {payment.status === 'AWAITING_APPROVAL' && payment.chargeDueAt && (
        <p className="payment-summary__notice">
          {perspective === 'customer'
            ? `${formatDateTime(payment.chargeDueAt)} tarihine kadar onaylamaz veya itiraz etmezsen kalan tutar kayıtlı kartından otomatik çekilir.`
            : `Müşteri ${formatDateTime(payment.chargeDueAt)} tarihine kadar yanıt vermezse kalan tutar otomatik tahsil edilir.`}
        </p>
      )}
      {payment.paidAt && <p className="payment-summary__line">Ödeme tarihi: {formatDateTime(payment.paidAt)}</p>}
      {/* Kart ve ödeme notları müşteriye yazılmıştır; usta yalnızca itiraz sebebini ve iade bilgisini görür. */}
      {payment.note && (perspective !== 'provider' || ['DISPUTED', 'REFUNDED'].includes(payment.status)) && (
        <p className="payment-summary__note">{payment.note}</p>
      )}
      {perspective === 'customer' && payment.cardSaved && ['DEPOSIT_PAID', 'AWAITING_APPROVAL'].includes(payment.status) && (
        <p className="payment-summary__line payment-summary__card">
          <CreditCard size={15} aria-hidden="true" /> Kartın iyzico'da güvenle saklanıyor.
        </p>
      )}
    </section>
  )
}
