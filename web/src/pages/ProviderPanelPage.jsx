import { CalendarDays, CheckCircle2, CircleCheck, Eye, Receipt, UserRoundPen, XCircle } from 'lucide-react'
import { useState } from 'react'
import BookingCard from '../components/booking/BookingCard'
import Alert from '../components/form/Alert'
import FormField from '../components/form/FormField'
import ProviderAvatar from '../components/provider/ProviderAvatar'
import Button from '../components/ui/Button'
import { EmptyState, ErrorState, LoadingState } from '../components/ui/StatusState'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import { CITIES } from '../data/turkeyCities'
import { useAsync } from '../hooks/useAsync'
import PriceItemsEditor, { EMPTY_ITEM, toPriceItems } from '../components/payment/PriceItemsEditor'
import { completeBooking, fetchProviderBookings, updateBookingStatus } from '../services/bookingService'
import { fetchCategories } from '../services/categoryService'
import { fetchMyProviderProfile, updateMyProviderProfile } from '../services/providerService'
import { BOOKING_STATUS, formatMoney, isFuture } from '../utils/format'
import { providerDetailPath } from '../utils/paths'
import '../components/booking/booking.css'
import '../components/form/form.css'
import './pages.css'
import './admin.css'

const STATUS_FILTERS = ['', 'PENDING', 'CONFIRMED', 'COMPLETED', 'REJECTED', 'CANCELLED']

export default function ProviderPanelPage() {
  const { user } = useAuth()
  const [tab, setTab] = useState('bookings')
  const profile = useAsync(() => fetchMyProviderProfile(), [])

  return (
    <main className="page">
      <section className="page-hero page-hero--compact">
        <div className="container">
          <h1>Usta Paneli</h1>
          <p>Merhaba {user.firstName}, sana gelen randevu taleplerini yönet ve profilini güncel tut.</p>
        </div>
      </section>

      <section className="section">
        <div className="container dashboard">
          {profile.data && !profile.data.approved && (
            <Alert type="warning" title="Profilin yönetici onayı bekliyor">
              Onaylanana kadar herkese açık usta listesinde görünmezsin. Bu sürede profilini tamamlayabilirsin: uzmanlık
              başlığı, tanıtım yazısı ve hizmet kategorilerini eklemeyi unutma.
            </Alert>
          )}

          <div className="tabs" role="tablist">
            <button type="button" role="tab" aria-selected={tab === 'bookings'} className={tab === 'bookings' ? 'is-active' : ''} onClick={() => setTab('bookings')}>
              <CalendarDays size={16} aria-hidden="true" /> Gelen randevular
            </button>
            <button type="button" role="tab" aria-selected={tab === 'profile'} className={tab === 'profile' ? 'is-active' : ''} onClick={() => setTab('profile')}>
              <UserRoundPen size={16} aria-hidden="true" /> Profilim
            </button>
          </div>

          {tab === 'bookings' ? <ProviderBookings /> : <ProfileEditor state={profile} />}
        </div>
      </section>
    </main>
  )
}

function ProviderBookings() {
  const toast = useToast()
  const [status, setStatus] = useState('PENDING')
  const { data, loading, error, reload } = useAsync(() => fetchProviderBookings({ status, size: 50 }), [status])
  const [busyId, setBusyId] = useState(null)
  const [pricingId, setPricingId] = useState(null)
  const [priceRows, setPriceRows] = useState([{ ...EMPTY_ITEM }])

  // Ödeme açıksa usta işi bitirirken ücreti kalem kalem girer; müşteri onaylayınca kayıtlı karttan çekilir.
  const openPricing = (booking) => {
    setPricingId(booking.id)
    setPriceRows([{ description: 'İşçilik', amount: '' }])
  }

  const submitCompletion = async (booking) => {
    const { items, total, error: priceError } = toPriceItems(priceRows, Number(booking.payment.depositAmount ?? 0))
    if (priceError) {
      toast.error(priceError)
      return
    }
    const remaining = Math.max(total - Number(booking.payment.depositAmount ?? 0), 0)
    if (!window.confirm(`Toplam ücret ${formatMoney(total)}. Müşteri onaylayınca kalan ${formatMoney(remaining)} kartından çekilecek. Gönderilsin mi?`)) return
    setBusyId(booking.id)
    try {
      await completeBooking(booking.id, items)
      toast.success('İş tamamlandı, ücret müşterinin onayına gönderildi.')
      setPricingId(null)
      reload()
    } catch (apiError) {
      toast.error(apiError.message)
    } finally {
      setBusyId(null)
    }
  }

  const change = async (booking, target, confirmText) => {
    if (confirmText && !window.confirm(confirmText)) return
    setBusyId(booking.id)
    try {
      await updateBookingStatus(booking.id, target)
      toast.success(`Randevu "${BOOKING_STATUS[target].label}" olarak güncellendi.`)
      reload()
    } catch (apiError) {
      toast.error(apiError.message)
    } finally {
      setBusyId(null)
    }
  }

  return (
    <>
      <nav className="chip-row" aria-label="Duruma göre filtrele">
        {STATUS_FILTERS.map((value) => (
          <button key={value || 'all'} type="button" className={`chip ${status === value ? 'is-active' : ''}`} onClick={() => setStatus(value)}>
            {value ? BOOKING_STATUS[value].label : 'Tümü'}
          </button>
        ))}
      </nav>

      {loading && <LoadingState label="Randevular yükleniyor…" />}
      {error && <ErrorState error={error} onRetry={reload} />}
      {data && data.content.length === 0 && (
        <EmptyState
          title={status ? `"${BOOKING_STATUS[status].label}" durumunda randevu yok` : 'Henüz randevu talebi gelmedi'}
          description="Müşteriler profilini seçip randevu oluşturduğunda talepler burada görünür."
        />
      )}
      {data && data.content.length > 0 && (
        <div className="booking-list">
          {data.content.map((booking) => {
            const busy = busyId === booking.id
            return (
              <BookingCard key={booking.id} booking={booking} perspective="provider">
                {booking.status === 'PENDING' && (
                  <>
                    <Button
                      size="sm"
                      disabled={busy || !isFuture(booking.scheduledAt) || booking.payment?.status === 'DEPOSIT_PENDING'}
                      title={booking.payment?.status === 'DEPOSIT_PENDING' ? 'Müşteri kaporayı ödeyince onaylayabilirsin' : undefined}
                      onClick={() => change(booking, 'CONFIRMED')}
                    >
                      <CircleCheck size={16} aria-hidden="true" /> Onayla
                    </Button>
                    <Button variant="secondary" size="sm" disabled={busy} onClick={() => change(booking, 'REJECTED', 'Bu randevu talebini reddetmek istediğine emin misin?')}>
                      <XCircle size={16} aria-hidden="true" /> Reddet
                    </Button>
                  </>
                )}
                {booking.status === 'CONFIRMED' &&
                  (booking.payment?.status === 'DEPOSIT_PAID' ? (
                    pricingId === booking.id ? (
                      <div className="inline-panel">
                        <h4>İş ücreti</h4>
                        {isFuture(booking.scheduledAt) && (
                          <p className="muted">Randevu saati henüz gelmedi. Yalnızca işi gerçekten bitirdiysen ücreti gönder.</p>
                        )}
                        <p className="muted">İşçilik ve kullandığın malzemeleri ayrı kalemler halinde yaz. Ödenen kapora toplamdan düşülür.</p>
                        <PriceItemsEditor rows={priceRows} onChange={setPriceRows} depositAmount={booking.payment.depositAmount} />
                        <div className="inline-panel__actions">
                          <Button size="sm" disabled={busy} onClick={() => submitCompletion(booking)}>
                            <CheckCircle2 size={16} aria-hidden="true" /> İşi tamamla ve ücreti gönder
                          </Button>
                          <Button size="sm" variant="ghost" onClick={() => setPricingId(null)}>
                            Vazgeç
                          </Button>
                        </div>
                      </div>
                    ) : (
                      <Button size="sm" disabled={busy} onClick={() => openPricing(booking)}>
                        <Receipt size={16} aria-hidden="true" /> Ücreti gir ve işi tamamla
                      </Button>
                    )
                  ) : (
                    <Button size="sm" disabled={busy} onClick={() => change(booking, 'COMPLETED', 'İşi tamamlandı olarak işaretlemek istiyor musun?')}>
                      <CheckCircle2 size={16} aria-hidden="true" /> Tamamlandı olarak işaretle
                    </Button>
                  ))}
              </BookingCard>
            )
          })}
        </div>
      )}
    </>
  )
}

function ProfileEditor({ state }) {
  const categories = useAsync(() => fetchCategories(), [])

  if (state.loading || categories.loading) return <LoadingState label="Profil yükleniyor…" />
  if (state.error) return <ErrorState error={state.error} onRetry={state.reload} />
  if (categories.error) return <ErrorState error={categories.error} onRetry={categories.reload} />

  return <ProfileForm key={state.data.profile.id} initial={state.data} categories={categories.data} onSaved={state.reload} />
}

function ProfileForm({ initial, categories, onSaved }) {
  const toast = useToast()
  const { profile, approved } = initial
  const [form, setForm] = useState({
    headline: profile.headline ?? '',
    photoUrl: profile.photoUrl ?? '',
    bio: profile.bio ?? '',
    experienceYears: profile.experienceYears ?? '',
    city: profile.city ?? '',
    district: profile.district ?? '',
    available: profile.available,
    categoryIds: profile.categories.map((category) => category.id),
  })
  const [errors, setErrors] = useState({})
  const [saving, setSaving] = useState(false)

  const update = (field) => (event) => {
    const value = event.target.type === 'checkbox' ? event.target.checked : event.target.value
    setForm((previous) => ({ ...previous, [field]: value }))
    setErrors((previous) => ({ ...previous, [field]: undefined }))
  }

  const toggleCategory = (id) => {
    setForm((previous) => ({
      ...previous,
      categoryIds: previous.categoryIds.includes(id)
        ? previous.categoryIds.filter((value) => value !== id)
        : [...previous.categoryIds, id],
    }))
    setErrors((previous) => ({ ...previous, categoryIds: undefined }))
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    const found = {}
    if (!form.city) found.city = 'Hizmet verdiğiniz ili seçin.'
    if (form.categoryIds.length === 0) found.categoryIds = 'En az bir hizmet kategorisi seçin.'
    if (form.photoUrl && !/^https:\/\/\S+$/i.test(form.photoUrl.trim())) found.photoUrl = 'Fotoğraf adresi https:// ile başlamalı.'
    const years = form.experienceYears === '' ? null : Number(form.experienceYears)
    if (years != null && (!Number.isInteger(years) || years < 0 || years > 80)) found.experienceYears = '0 ile 80 arasında bir sayı girin.'
    setErrors(found)
    if (Object.keys(found).length > 0) return

    setSaving(true)
    try {
      await updateMyProviderProfile({
        headline: form.headline.trim() || null,
        photoUrl: form.photoUrl.trim() || null,
        bio: form.bio.trim() || null,
        experienceYears: years,
        city: form.city,
        district: form.district.trim() || null,
        available: form.available,
        categoryIds: form.categoryIds,
      })
      toast.success('Profilin kaydedildi.')
      onSaved()
    } catch (apiError) {
      setErrors(apiError.fieldErrors ?? {})
      toast.error(apiError.message)
      setSaving(false)
    }
  }

  const preview = { ...profile, photoUrl: /^https:\/\//i.test(form.photoUrl) ? form.photoUrl : null }

  return (
    <div className="profile-editor">
      <aside className="profile-editor__preview panel">
        <div className="profile-editor__photo">
          <ProviderAvatar provider={preview} />
        </div>
        <strong>
          {profile.firstName} {profile.lastName}
        </strong>
        <span className="provider-card__title">{form.headline || 'Uzmanlık başlığı eklenmedi'}</span>
        {approved ? (
          <Button to={providerDetailPath(profile.id)} variant="secondary" size="sm">
            <Eye size={16} aria-hidden="true" /> Herkese açık profilim
          </Button>
        ) : (
          <span className="muted">Onaydan sonra herkese açık olacak</span>
        )}
      </aside>

      <form className="panel form-grid" onSubmit={handleSubmit} noValidate>
        <div className="field--full">
          <FormField label="Uzmanlık başlığı" optional value={form.headline} onChange={update('headline')} maxLength={80} placeholder="Örn. Elektrik Ustası" error={errors.headline} />
        </div>
        <div className="field--full">
          <FormField
            label="Profil fotoğrafı adresi"
            optional
            value={form.photoUrl}
            onChange={update('photoUrl')}
            maxLength={500}
            placeholder="https://…"
            hint="https:// ile başlayan bir görsel bağlantısı yapıştır."
            error={errors.photoUrl}
          />
        </div>
        <div className="field--full">
          <FormField
            label="Hakkımda"
            optional
            error={errors.bio}
            hint={`${form.bio.length}/2000 karakter`}
            render={(props) => (
              <textarea className="field__control" {...props} value={form.bio} onChange={update('bio')} maxLength={2000} placeholder="Deneyimlerin, uzman olduğun işler, çalışma şeklin…" />
            )}
          />
        </div>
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
        <FormField label="İlçe / hizmet bölgesi" optional value={form.district} onChange={update('district')} maxLength={60} error={errors.district} />
        <FormField label="Deneyim (yıl)" optional type="number" min={0} max={80} value={form.experienceYears} onChange={update('experienceYears')} error={errors.experienceYears} />
        <label className="toggle-field">
          <input type="checkbox" checked={form.available} onChange={update('available')} />
          <span>
            <strong>Yeni randevu kabul ediyorum</strong>
            <small>Kapatırsan profilin görünür kalır ama randevu alınamaz.</small>
          </span>
        </label>

        <fieldset className="field--full category-picker">
          <legend className="field__label">Hizmet verdiğin kategoriler</legend>
          <div className="chip-row chip-row--static">
            {categories.map((category) => (
              <label key={category.id} className={`chip chip--check ${form.categoryIds.includes(category.id) ? 'is-active' : ''}`}>
                <input type="checkbox" checked={form.categoryIds.includes(category.id)} onChange={() => toggleCategory(category.id)} />
                {category.name}
              </label>
            ))}
          </div>
          {errors.categoryIds && <p className="field__error">{errors.categoryIds}</p>}
        </fieldset>

        <div className="field--full">
          <Button type="submit" size="lg" disabled={saving}>
            {saving ? 'Kaydediliyor…' : 'Profili Kaydet'}
          </Button>
        </div>
      </form>
    </div>
  )
}
