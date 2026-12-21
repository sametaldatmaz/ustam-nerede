import { ArrowLeft, CalendarCheck, MapPin } from 'lucide-react'
import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import Alert from '../components/form/Alert'
import FormField from '../components/form/FormField'
import ProviderAvatar from '../components/provider/ProviderAvatar'
import Button from '../components/ui/Button'
import RatingStars from '../components/ui/RatingStars'
import { EmptyState, ErrorState, LoadingState } from '../components/ui/StatusState'
import { useToast } from '../context/ToastContext'
import { CITIES, DISTRICTS } from '../data/turkeyCities'
import { useAsync } from '../hooks/useAsync'
import { createBooking } from '../services/bookingService'
import { fetchPaymentConfig } from '../services/paymentService'
import { formatMoney } from '../utils/format'
import { fetchProvider } from '../services/providerService'
import { PATHS, paymentPath, providerDetailPath } from '../utils/paths'
import { collectErrors } from '../utils/validation'
import '../components/form/form.css'
import '../components/payment/payment.css'
import './pages.css'

const TIME_SLOTS = Array.from({ length: 12 }, (_, index) => `${String(8 + index).padStart(2, '0')}:00`)

const todayIso = () => {
  const now = new Date()
  return new Date(now.getTime() - now.getTimezoneOffset() * 60000).toISOString().slice(0, 10)
}

const EMPTY_FORM = { categoryId: '', date: '', time: '', city: '', district: '', addressLine: '', description: '' }

// Alanlar backend BookingCreateRequest ile birebir aynıdır. Aynı kurallar backend'de de denetlenir.
function validate(form) {
  const scheduled = form.date && form.time ? new Date(`${form.date}T${form.time}`) : null
  return collectErrors({
    categoryId: !form.categoryId && 'Hizmet kategorisini seçin.',
    date: !form.date ? 'Tarih seçin.' : form.date < todayIso() && 'Geçmiş bir tarih seçilemez.',
    time: !form.time ? 'Saat seçin.' : scheduled && scheduled < new Date() && 'Geçmiş bir saat seçilemez.',
    city: !form.city && 'İl seçin.',
    district: !form.district.trim() ? 'İlçe girin.' : form.district.length > 60 && 'İlçe en fazla 60 karakter olabilir.',
    addressLine: !form.addressLine.trim()
      ? 'Açık adresi girin.'
      : form.addressLine.length > 255 && 'Adres en fazla 255 karakter olabilir.',
    description: !form.description.trim()
      ? 'Yapılacak işi kısaca anlatın.'
      : form.description.length > 1000 && 'Açıklama en fazla 1000 karakter olabilir.',
  })
}

// Backend alan adı -> form alan adı (scheduledAt hatası saat alanında gösterilir).
const SERVER_FIELD = { scheduledAt: 'time', addressLine: 'addressLine', categoryId: 'categoryId', city: 'city', district: 'district', description: 'description' }

export default function BookingPage() {
  const { providerId } = useParams()
  const navigate = useNavigate()
  const toast = useToast()
  const { data: provider, loading, error, reload } = useAsync(() => fetchProvider(providerId), [providerId])
  const [form, setForm] = useState(EMPTY_FORM)
  const [errors, setErrors] = useState({})
  const [submitting, setSubmitting] = useState(false)
  const [serverError, setServerError] = useState(null)
  const payment = useAsync(() => fetchPaymentConfig().catch(() => ({ enabled: false })), [])
  const paymentEnabled = Boolean(payment.data?.enabled)
  const [termsAccepted, setTermsAccepted] = useState(false)

  if (loading) {
    return (
      <main className="page container section">
        <LoadingState label="Usta bilgileri yükleniyor…" />
      </main>
    )
  }
  if (error) {
    return (
      <main className="page container section">
        {error.status === 404 ? (
          <EmptyState
            title="Usta bulunamadı"
            action={
              <Button to={PATHS.providers} variant="secondary" size="sm">
                Ustalara dön
              </Button>
            }
          />
        ) : (
          <ErrorState error={error} onRetry={reload} />
        )}
      </main>
    )
  }

  const categories = provider.categories
  const selectedCategoryId = form.categoryId || (categories.length === 1 ? String(categories[0].id) : '')
  const districts = DISTRICTS[form.city] ?? []

  const update = (field) => (event) => {
    const value = event.target.value
    setForm((previous) => ({ ...previous, [field]: value, ...(field === 'city' ? { district: '' } : {}) }))
    setErrors((previous) => ({ ...previous, [field]: undefined }))
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    const values = { ...form, categoryId: selectedCategoryId }
    const found = validate(values)
    if (paymentEnabled && !termsAccepted) found.paymentTermsAccepted = 'Devam etmek için ödeme koşullarını kabul etmelisin.'
    setErrors(found)
    setServerError(null)
    if (Object.keys(found).length > 0) return

    setSubmitting(true)
    try {
      const created = await createBooking({
        providerId: provider.id,
        categoryId: Number(values.categoryId),
        scheduledAt: `${values.date}T${values.time}`,
        city: values.city,
        district: values.district.trim(),
        addressLine: values.addressLine.trim(),
        description: values.description.trim(),
        paymentTermsAccepted: paymentEnabled ? termsAccepted : undefined,
      })
      if (created.payment?.status === 'DEPOSIT_PENDING') {
        toast.success('Randevu oluşturuldu. Talebin ustaya iletilmesi için kaporayı öde.')
        navigate(paymentPath(created.id, 'deposit'))
        return
      }
      toast.success('Randevu talebin ustaya iletildi. Durumunu "Randevularım" sayfasından takip edebilirsin.')
      navigate(PATHS.myBookings)
    } catch (apiError) {
      const fieldErrors = Object.fromEntries(
        Object.entries(apiError.fieldErrors ?? {}).map(([field, message]) => [SERVER_FIELD[field] ?? field, message]),
      )
      setErrors(fieldErrors)
      setServerError(apiError.message)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main className="page">
      <section className="page-hero page-hero--compact">
        <div className="container">
          <Link to={providerDetailPath(provider.id)} className="back-link back-link--light">
            <ArrowLeft size={16} aria-hidden="true" /> Usta profiline dön
          </Link>
          <h1>Randevu Oluştur</h1>
          <p>Tarih, saat ve adresini seç; randevu talebin doğrudan ustaya iletilsin.</p>
        </div>
      </section>

      <section className="section">
        <div className="container booking-layout">
          <aside className="booking-provider">
            <div className="booking-provider__photo">
              <ProviderAvatar provider={provider} />
            </div>
            <div className="booking-provider__body">
              <h2>
                {provider.firstName} {provider.lastName}
              </h2>
              <p className="provider-card__title">{provider.headline || categories[0]?.name}</p>
              {provider.reviewCount > 0 && (
                <RatingStars value={Number(provider.averageRating)} count={provider.reviewCount} size={15} />
              )}
              {provider.city && (
                <p className="muted">
                  <MapPin size={15} aria-hidden="true" /> {[provider.district, provider.city].filter(Boolean).join(', ')}
                </p>
              )}
            </div>
          </aside>

          <div className="panel booking-form">
            {!provider.available && (
              <Alert type="warning" title="Bu usta şu anda yeni randevu kabul etmiyor" />
            )}
            {serverError && <Alert type="error" title={serverError} />}

            <form className="form-grid" onSubmit={handleSubmit} noValidate>
              <div className="field--full">
                <FormField
                  label="Hizmet kategorisi"
                  error={errors.categoryId}
                  render={(props) => (
                    <select className="field__control" {...props} value={selectedCategoryId} onChange={update('categoryId')}>
                      <option value="">Seçin</option>
                      {categories.map((category) => (
                        <option key={category.id} value={category.id}>
                          {category.name}
                        </option>
                      ))}
                    </select>
                  )}
                />
              </div>

              <FormField label="Tarih" type="date" min={todayIso()} value={form.date} onChange={update('date')} error={errors.date} />
              <FormField
                label="Saat"
                error={errors.time}
                render={(props) => (
                  <select className="field__control" {...props} value={form.time} onChange={update('time')}>
                    <option value="">Saat seçin</option>
                    {TIME_SLOTS.map((slot) => (
                      <option key={slot} value={slot}>
                        {slot}
                      </option>
                    ))}
                  </select>
                )}
              />

              <FormField
                label="İl"
                error={errors.city}
                render={(props) => (
                  <select className="field__control" {...props} value={form.city} onChange={update('city')}>
                    <option value="">İl seçin</option>
                    {CITIES.map((name) => (
                      <option key={name} value={name}>
                        {name}
                      </option>
                    ))}
                  </select>
                )}
              />
              <FormField
                label="İlçe"
                error={errors.district}
                render={(props) =>
                  districts.length > 0 ? (
                    <select className="field__control" {...props} value={form.district} onChange={update('district')}>
                      <option value="">İlçe seçin</option>
                      {districts.map((name) => (
                        <option key={name} value={name}>
                          {name}
                        </option>
                      ))}
                    </select>
                  ) : (
                    <input
                      className="field__control"
                      {...props}
                      value={form.district}
                      onChange={update('district')}
                      maxLength={60}
                      placeholder="İlçe adı"
                    />
                  )
                }
              />

              <div className="field--full">
                <FormField
                  label="Açık adres"
                  value={form.addressLine}
                  onChange={update('addressLine')}
                  error={errors.addressLine}
                  maxLength={255}
                  placeholder="Mahalle, cadde/sokak, bina ve daire no"
                  hint="Açık adresin yalnızca usta randevuyu onayladıktan sonra ustaya gösterilir."
                />
              </div>

              <div className="field--full">
                <FormField
                  label="Yapılacak iş"
                  error={errors.description}
                  hint={`${form.description.length}/1000 karakter`}
                  render={(props) => (
                    <textarea
                      className="field__control"
                      {...props}
                      value={form.description}
                      onChange={update('description')}
                      maxLength={1000}
                      placeholder="Örn. Mutfak lavabosunun altından su sızıyor, bataryanın da değişmesi gerekebilir."
                    />
                  )}
                />
              </div>

              {paymentEnabled && (
                <div className="field--full">
                  <label className={`terms-check ${errors.paymentTermsAccepted ? 'terms-check--error' : ''}`}>
                    <input
                      type="checkbox"
                      checked={termsAccepted}
                      onChange={(event) => {
                        setTermsAccepted(event.target.checked)
                        setErrors((previous) => ({ ...previous, paymentTermsAccepted: undefined }))
                      }}
                    />
                    <span>
                      <strong>{formatMoney(payment.data.depositAmount)} kapora</strong> ödeyeceğimi ve kartımın iyzico'da saklanacağını
                      kabul ediyorum. Usta işi bitirince ücreti kalem kalem girer; kaporayı düşüp kalan tutarı onayıma sunar.{' '}
                      {payment.data.approvalHours} saat içinde onaylamaz veya itiraz etmezsem kalan tutar kayıtlı kartımdan çekilir.
                      Randevu reddedilir ya da iptal edilirse kapora iade edilir.
                    </span>
                  </label>
                  {errors.paymentTermsAccepted && <p className="field__error">{errors.paymentTermsAccepted}</p>}
                </div>
              )}

              <div className="field--full">
                <Button type="submit" size="lg" block disabled={submitting || !provider.available}>
                  <CalendarCheck size={18} aria-hidden="true" /> {submitting ? 'Gönderiliyor…' : 'Randevu Talebini Gönder'}
                </Button>
              </div>
            </form>
          </div>
        </div>
      </section>
    </main>
  )
}
