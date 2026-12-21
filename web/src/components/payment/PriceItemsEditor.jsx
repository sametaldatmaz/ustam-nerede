import { Plus, Trash2 } from 'lucide-react'
import { formatMoney } from '../../utils/format'
import './payment.css'

export const EMPTY_ITEM = { description: '', amount: '' }

/** Kalemleri backend'e gönderilecek biçime çevirir; geçersizse hata metni döner. */
export function toPriceItems(rows, minimumTotal = 0) {
  const items = rows
    .filter((row) => row.description.trim() || row.amount !== '')
    .map((row) => ({ description: row.description.trim(), amount: Number(String(row.amount).replace(',', '.')) }))
  if (items.length === 0) return { error: 'En az bir ücret kalemi girin (ör. İşçilik).' }
  if (items.some((item) => item.description.length < 2)) return { error: 'Her kalemin açıklamasını yazın.' }
  if (items.some((item) => !Number.isFinite(item.amount) || item.amount < 1)) return { error: 'Her kalem için 1 TL veya üzeri bir tutar girin.' }
  const total = items.reduce((sum, item) => sum + item.amount, 0)
  if (total < minimumTotal) return { error: `Toplam ücret kaporadan (${formatMoney(minimumTotal)}) az olamaz.` }
  return { items, total }
}

/** Ücret kalemleri (işçilik, malzeme...) giriş tablosu. Usta panelinde ve yönetici itiraz kararında kullanılır. */
export default function PriceItemsEditor({ rows, onChange, depositAmount }) {
  const update = (index, field) => (event) =>
    onChange(rows.map((row, i) => (i === index ? { ...row, [field]: event.target.value } : row)))
  const remove = (index) => onChange(rows.filter((_, i) => i !== index))
  const total = rows.reduce((sum, row) => sum + (Number(String(row.amount).replace(',', '.')) || 0), 0)
  const deposit = Number(depositAmount ?? 0)

  return (
    <div className="price-editor">
      {rows.map((row, index) => (
        <div className="price-editor__row" key={index}>
          <input
            className="field__control"
            aria-label={`Kalem ${index + 1} açıklaması`}
            placeholder={index === 0 ? 'İşçilik' : 'Malzeme (ör. Musluk bataryası)'}
            value={row.description}
            maxLength={150}
            onChange={update(index, 'description')}
          />
          <input
            className="field__control price-editor__amount"
            aria-label={`Kalem ${index + 1} tutarı (TL)`}
            inputMode="decimal"
            placeholder="0,00"
            value={row.amount}
            onChange={update(index, 'amount')}
          />
          <button type="button" className="icon-button" onClick={() => remove(index)} disabled={rows.length === 1} aria-label="Kalemi sil">
            <Trash2 size={16} aria-hidden="true" />
          </button>
        </div>
      ))}
      <button type="button" className="price-editor__add" onClick={() => onChange([...rows, { ...EMPTY_ITEM }])} disabled={rows.length >= 20}>
        <Plus size={16} aria-hidden="true" /> Kalem ekle
      </button>
      <dl className="price-editor__totals">
        <div>
          <dt>Toplam</dt>
          <dd>{formatMoney(total)}</dd>
        </div>
        <div>
          <dt>Ödenen kapora</dt>
          <dd>−{formatMoney(deposit)}</dd>
        </div>
        <div className="price-editor__remaining">
          <dt>Müşteriden alınacak</dt>
          <dd>{formatMoney(Math.max(total - deposit, 0))}</dd>
        </div>
      </dl>
    </div>
  )
}
