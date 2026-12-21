import { CalendarDays, CreditCard, HardHat, LayoutGrid, LayoutDashboard, Plus, Star, UserCheck, Users } from 'lucide-react'
import { useState } from 'react'
import { Link } from 'react-router-dom'
import BookingCard from '../components/booking/BookingCard'
import PriceItemsEditor, { toPriceItems } from '../components/payment/PriceItemsEditor'
import FormField from '../components/form/FormField'
import Button from '../components/ui/Button'
import { EmptyState, ErrorState, LoadingState } from '../components/ui/StatusState'
import { useToast } from '../context/ToastContext'
import { useAsync } from '../hooks/useAsync'
import {
  fetchAdminBookings,
  fetchAdminProviders,
  fetchAllCategories,
  fetchStats,
  fetchUsers,
  setProviderApproved,
  setUserEnabled,
} from '../services/adminService'
import { createCategory, deleteCategory, updateCategory } from '../services/categoryService'
import { fetchPaymentIssues, resolvePayment } from '../services/paymentService'
import { BOOKING_STATUS, ROLE_LABELS, formatDate, formatMoney } from '../utils/format'
import { providerDetailPath } from '../utils/paths'
import '../components/booking/booking.css'
import '../components/form/form.css'
import './pages.css'
import './admin.css'

const TABS = [
  { key: 'overview', label: 'Özet', icon: LayoutDashboard },
  { key: 'users', label: 'Kullanıcılar', icon: Users },
  { key: 'providers', label: 'Ustalar', icon: HardHat },
  { key: 'bookings', label: 'Randevular', icon: CalendarDays },
  { key: 'payments', label: 'Ödeme sorunları', icon: CreditCard },
  { key: 'categories', label: 'Kategoriler', icon: LayoutGrid },
]

/** Yönetici paneli. Tüm uçlar backend'de ROLE_ADMIN ile korunur. */
export default function AdminPage() {
  const [tab, setTab] = useState('overview')

  return (
    <main className="page">
      <section className="page-hero page-hero--compact">
        <div className="container">
          <h1>Yönetim Paneli</h1>
          <p>Kullanıcıları, ustaları, randevuları ve hizmet kategorilerini buradan yönet.</p>
        </div>
      </section>

      <section className="section">
        <div className="container dashboard">
          <div className="tabs" role="tablist">
            {TABS.map(({ key, label, icon: Icon }) => (
              <button key={key} type="button" role="tab" aria-selected={tab === key} className={tab === key ? 'is-active' : ''} onClick={() => setTab(key)}>
                <Icon size={16} aria-hidden="true" /> {label}
              </button>
            ))}
          </div>

          {tab === 'overview' && <Overview onNavigate={setTab} />}
          {tab === 'users' && <UsersTab />}
          {tab === 'providers' && <ProvidersTab />}
          {tab === 'bookings' && <BookingsTab />}
          {tab === 'payments' && <PaymentIssuesTab />}
          {tab === 'categories' && <CategoriesTab />}
        </div>
      </section>
    </main>
  )
}

function Overview({ onNavigate }) {
  const { data, loading, error, reload } = useAsync(() => fetchStats(), [])
  if (loading) return <LoadingState label="Özet yükleniyor…" />
  if (error) return <ErrorState error={error} onRetry={reload} />

  const cards = [
    { label: 'Toplam kullanıcı', value: data.totalUsers, icon: Users, tab: 'users' },
    { label: 'Müşteri', value: data.customers, icon: UserCheck, tab: 'users' },
    { label: 'Usta', value: data.providers, icon: HardHat, tab: 'providers', note: data.pendingProviders > 0 ? `${data.pendingProviders} onay bekliyor` : null },
    { label: 'Toplam randevu', value: data.totalBookings, icon: CalendarDays, tab: 'bookings' },
    { label: 'Aktif kategori', value: data.activeCategories, icon: LayoutGrid, tab: 'categories' },
    { label: 'Değerlendirme', value: data.reviews, icon: Star },
  ]

  return (
    <>
      <div className="stat-grid">
        {cards.map(({ label, value, icon: Icon, tab, note }) => (
          <button key={label} type="button" className="stat-card" onClick={() => tab && onNavigate(tab)} disabled={!tab}>
            <span className="stat-card__icon">
              <Icon size={20} aria-hidden="true" />
            </span>
            <span className="stat-card__value">{value}</span>
            <span className="stat-card__label">{label}</span>
            {note && <span className="stat-card__note">{note}</span>}
          </button>
        ))}
      </div>
      <div className="panel">
        <h2>Randevu durumları</h2>
        <ul className="status-bars">
          {Object.entries(data.bookingsByStatus).map(([status, count]) => (
            <li key={status}>
              <span>{BOOKING_STATUS[status].label}</span>
              <span className="status-bars__track">
                <span style={{ width: `${data.totalBookings ? (count / data.totalBookings) * 100 : 0}%` }} className={`status-bars__fill status-bars__fill--${BOOKING_STATUS[status].tone}`} />
              </span>
              <strong>{count}</strong>
            </li>
          ))}
        </ul>
      </div>
    </>
  )
}

function UsersTab() {
  const toast = useToast()
  const [role, setRole] = useState('')
  const { data, loading, error, reload } = useAsync(() => fetchUsers({ role, size: 50 }), [role])

  const toggle = async (user) => {
    try {
      await setUserEnabled(user.id, !user.enabled)
      toast.success(user.enabled ? 'Hesap devre dışı bırakıldı.' : 'Hesap yeniden etkinleştirildi.')
      reload()
    } catch (apiError) {
      toast.error(apiError.message)
    }
  }

  return (
    <>
      <FilterChips value={role} onChange={setRole} options={[['', 'Tümü'], ...Object.entries(ROLE_LABELS)]} />
      {loading && <LoadingState />}
      {error && <ErrorState error={error} onRetry={reload} />}
      {data && data.content.length === 0 && <EmptyState title="Kullanıcı bulunamadı" />}
      {data && data.content.length > 0 && (
        <div className="table-wrap">
          <table className="data-table">
            <thead>
              <tr>
                <th>Ad Soyad</th>
                <th>E-posta</th>
                <th>Telefon</th>
                <th>Rol</th>
                <th>Kayıt</th>
                <th>Durum</th>
                <th aria-label="İşlem" />
              </tr>
            </thead>
            <tbody>
              {data.content.map((user) => (
                <tr key={user.id}>
                  <td>
                    {user.firstName} {user.lastName}
                  </td>
                  <td>{user.email}</td>
                  <td>{user.phone ?? '—'}</td>
                  <td>{ROLE_LABELS[user.role]}</td>
                  <td>{formatDate(user.createdAt)}</td>
                  <td>
                    <span className={`pill ${user.enabled ? 'pill--ok' : 'pill--off'}`}>{user.enabled ? 'Aktif' : 'Kapalı'}</span>
                  </td>
                  <td>
                    {user.role !== 'ADMIN' && (
                      <Button variant="secondary" size="sm" onClick={() => toggle(user)}>
                        {user.enabled ? 'Devre dışı bırak' : 'Etkinleştir'}
                      </Button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          <TotalNote page={data} />
        </div>
      )}
    </>
  )
}

function ProvidersTab() {
  const toast = useToast()
  const [filter, setFilter] = useState('false')
  const approved = filter === '' ? undefined : filter === 'true'
  const { data, loading, error, reload } = useAsync(() => fetchAdminProviders({ approved, size: 50 }), [filter])

  const toggle = async (provider) => {
    try {
      await setProviderApproved(provider.profile.id, !provider.approved)
      toast.success(provider.approved ? 'Usta onayı kaldırıldı; listede görünmeyecek.' : 'Usta onaylandı; artık listede görünüyor.')
      reload()
    } catch (apiError) {
      toast.error(apiError.message)
    }
  }

  return (
    <>
      <FilterChips value={filter} onChange={setFilter} options={[['false', 'Onay bekleyen'], ['true', 'Onaylı'], ['', 'Tümü']]} />
      {loading && <LoadingState />}
      {error && <ErrorState error={error} onRetry={reload} />}
      {data && data.content.length === 0 && <EmptyState title={filter === 'false' ? 'Onay bekleyen usta yok' : 'Usta bulunamadı'} />}
      {data && data.content.length > 0 && (
        <div className="table-wrap">
          <table className="data-table">
            <thead>
              <tr>
                <th>Usta</th>
                <th>İletişim</th>
                <th>Bölge</th>
                <th>Kategoriler</th>
                <th>Puan</th>
                <th>Durum</th>
                <th aria-label="İşlem" />
              </tr>
            </thead>
            <tbody>
              {data.content.map((provider) => {
                const { profile } = provider
                return (
                  <tr key={profile.id}>
                    <td>
                      <strong>
                        {profile.firstName} {profile.lastName}
                      </strong>
                      <small className="table-sub">{profile.headline ?? 'Başlık yok'}</small>
                    </td>
                    <td>
                      {provider.email}
                      <small className="table-sub">{provider.phone ?? 'Telefon yok'}</small>
                    </td>
                    <td>{[profile.district, profile.city].filter(Boolean).join(', ')}</td>
                    <td>{profile.categories.map((category) => category.name).join(', ') || '—'}</td>
                    <td>{profile.reviewCount > 0 ? `${Number(profile.averageRating).toFixed(1)} (${profile.reviewCount})` : '—'}</td>
                    <td>
                      <span className={`pill ${provider.approved ? 'pill--ok' : 'pill--wait'}`}>{provider.approved ? 'Onaylı' : 'Onay bekliyor'}</span>
                      {!provider.enabled && <span className="pill pill--off">Hesap kapalı</span>}
                    </td>
                    <td className="table-actions">
                      <Button size="sm" variant={provider.approved ? 'secondary' : 'primary'} onClick={() => toggle(provider)}>
                        {provider.approved ? 'Onayı kaldır' : 'Onayla'}
                      </Button>
                      {provider.approved && (
                        <Link to={providerDetailPath(profile.id)} className="table-link">
                          Profil
                        </Link>
                      )}
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
          <TotalNote page={data} />
        </div>
      )}
    </>
  )
}

function BookingsTab() {
  const [status, setStatus] = useState('')
  const { data, loading, error, reload } = useAsync(() => fetchAdminBookings({ status, size: 50 }), [status])

  return (
    <>
      <FilterChips value={status} onChange={setStatus} options={[['', 'Tümü'], ...Object.entries(BOOKING_STATUS).map(([key, value]) => [key, value.label])]} />
      {loading && <LoadingState />}
      {error && <ErrorState error={error} onRetry={reload} />}
      {data && data.content.length === 0 && <EmptyState title="Randevu bulunamadı" />}
      {data && data.content.length > 0 && (
        <>
          <div className="booking-list">
            {data.content.map((booking) => (
              <BookingCard key={booking.id} booking={booking} perspective="admin" />
            ))}
          </div>
          <TotalNote page={data} />
        </>
      )}
    </>
  )
}

/**
 * Müşterinin itiraz ettiği ücretler ve kayıtlı karttan çekilemeyen ödemeler.
 * İtirazda yönetici ücreti aynen onaylayabilir ya da kalemleri düzelterek onaylar; kalan tutar kayıtlı karttan çekilir.
 * Çekilemeyen ödemeleri müşteri kendisi öder (yeni randevu alması bu ödeme yapılana kadar engellidir).
 */
function PaymentIssuesTab() {
  const toast = useToast()
  const { data, loading, error, reload } = useAsync(() => fetchPaymentIssues({ size: 50 }), [])
  const [editingId, setEditingId] = useState(null)
  const [rows, setRows] = useState([])
  const [busyId, setBusyId] = useState(null)

  const resolve = async (booking, items) => {
    const label = items ? 'düzeltilmiş ücretle' : 'ustanın girdiği ücretle'
    if (!window.confirm(`İtiraz ${label} sonuçlandırılsın mı? Kalan tutar müşterinin kayıtlı kartından çekilecek.`)) return
    setBusyId(booking.id)
    try {
      const updated = await resolvePayment(booking.id, items)
      if (updated.payment.status === 'PAID') toast.success('Ödeme alındı, itiraz kapatıldı.')
      else toast.error(updated.payment.note ?? 'Karttan çekilemedi; müşteri kalan tutarı kendisi ödeyecek.')
      setEditingId(null)
      reload()
    } catch (apiError) {
      toast.error(apiError.message)
    } finally {
      setBusyId(null)
    }
  }

  const resolveWithEdits = (booking) => {
    const { items, error: priceError } = toPriceItems(rows, Number(booking.payment.depositAmount ?? 0))
    if (priceError) {
      toast.error(priceError)
      return
    }
    resolve(booking, items)
  }

  return (
    <>
      {loading && <LoadingState />}
      {error && <ErrorState error={error} onRetry={reload} />}
      {data && data.content.length === 0 && (
        <EmptyState title="Bekleyen ödeme sorunu yok" description="Müşteri itirazları ve karttan çekilemeyen ödemeler burada görünür." />
      )}
      {data && data.content.length > 0 && (
        <>
          <div className="booking-list">
            {data.content.map((booking) => {
              const busy = busyId === booking.id
              const disputed = booking.payment.status === 'DISPUTED'
              return (
                <BookingCard key={booking.id} booking={booking} perspective="admin">
                  {!disputed && <span className="muted">Müşterinin kalan {formatMoney(booking.payment.remainingAmount)} tutarı ödemesi bekleniyor.</span>}
                  {disputed && editingId !== booking.id && (
                    <>
                      <Button size="sm" disabled={busy} onClick={() => resolve(booking, null)}>
                        Ücreti onayla ve tahsil et
                      </Button>
                      <Button
                        size="sm"
                        variant="secondary"
                        onClick={() => {
                          setEditingId(booking.id)
                          setRows(booking.payment.items.map((item) => ({ description: item.description, amount: String(item.amount) })))
                        }}
                      >
                        Ücreti düzelt
                      </Button>
                    </>
                  )}
                  {disputed && editingId === booking.id && (
                    <div className="inline-panel">
                      <h4>Düzeltilmiş ücret</h4>
                      <PriceItemsEditor rows={rows} onChange={setRows} depositAmount={booking.payment.depositAmount} />
                      <div className="inline-panel__actions">
                        <Button size="sm" disabled={busy} onClick={() => resolveWithEdits(booking)}>
                          Düzeltilmiş ücretle tahsil et
                        </Button>
                        <Button size="sm" variant="ghost" onClick={() => setEditingId(null)}>
                          Vazgeç
                        </Button>
                      </div>
                    </div>
                  )}
                </BookingCard>
              )
            })}
          </div>
          <TotalNote page={data} />
        </>
      )}
    </>
  )
}

const EMPTY_CATEGORY = { name: '', description: '' }

function CategoriesTab() {
  const toast = useToast()
  const { data, loading, error, reload } = useAsync(() => fetchAllCategories(), [])
  const [form, setForm] = useState(EMPTY_CATEGORY)
  const [editingId, setEditingId] = useState(null)
  const [fieldError, setFieldError] = useState(null)
  const [saving, setSaving] = useState(false)

  const startEdit = (category) => {
    setEditingId(category.id)
    setForm({ name: category.name, description: category.description ?? '' })
    setFieldError(null)
  }

  const reset = () => {
    setEditingId(null)
    setForm(EMPTY_CATEGORY)
    setFieldError(null)
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    if (!form.name.trim()) {
      setFieldError('Kategori adı gerekli.')
      return
    }
    setSaving(true)
    try {
      const body = { name: form.name.trim(), description: form.description.trim() || null }
      if (editingId) await updateCategory(editingId, body)
      else await createCategory(body)
      toast.success(editingId ? 'Kategori güncellendi.' : 'Kategori eklendi.')
      reset()
      reload()
    } catch (apiError) {
      setFieldError(apiError.fieldErrors?.name ?? apiError.message)
    } finally {
      setSaving(false)
    }
  }

  const setActive = async (category, active) => {
    if (!active && !window.confirm(`"${category.name}" kategorisi silinsin mi? Geçmiş randevular korunur, kategori listelerden kalkar.`)) return
    try {
      if (active) await updateCategory(category.id, { name: category.name, description: category.description, active: true })
      else await deleteCategory(category.id)
      toast.success(active ? 'Kategori yeniden etkinleştirildi.' : 'Kategori silindi (pasifleştirildi).')
      reload()
    } catch (apiError) {
      toast.error(apiError.message)
    }
  }

  return (
    <div className="admin-categories">
      <form className="panel form-grid" onSubmit={handleSubmit} noValidate>
        <h2 className="field--full">{editingId ? 'Kategoriyi düzenle' : 'Yeni kategori'}</h2>
        <div className="field--full">
          <FormField label="Kategori adı" value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} maxLength={60} error={fieldError} />
        </div>
        <div className="field--full">
          <FormField label="Açıklama" optional value={form.description} onChange={(event) => setForm({ ...form, description: event.target.value })} maxLength={255} />
        </div>
        <div className="field--full booking-card__actions">
          <Button type="submit" size="sm" disabled={saving}>
            <Plus size={16} aria-hidden="true" /> {editingId ? 'Kaydet' : 'Ekle'}
          </Button>
          {editingId && (
            <Button variant="ghost" size="sm" onClick={reset}>
              Vazgeç
            </Button>
          )}
        </div>
      </form>

      <div>
        {loading && <LoadingState />}
        {error && <ErrorState error={error} onRetry={reload} />}
        {data && (
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Kategori</th>
                  <th>Durum</th>
                  <th aria-label="İşlem" />
                </tr>
              </thead>
              <tbody>
                {data.map((category) => (
                  <tr key={category.id}>
                    <td>
                      <strong>{category.name}</strong>
                      <small className="table-sub">{category.description ?? ''}</small>
                    </td>
                    <td>
                      <span className={`pill ${category.active ? 'pill--ok' : 'pill--off'}`}>{category.active ? 'Aktif' : 'Silinmiş'}</span>
                    </td>
                    <td className="table-actions">
                      <Button variant="secondary" size="sm" onClick={() => startEdit(category)}>
                        Düzenle
                      </Button>
                      {category.active ? (
                        <Button variant="ghost" size="sm" onClick={() => setActive(category, false)}>
                          Sil
                        </Button>
                      ) : (
                        <Button variant="ghost" size="sm" onClick={() => setActive(category, true)}>
                          Geri al
                        </Button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  )
}

function FilterChips({ value, onChange, options }) {
  return (
    <nav className="chip-row" aria-label="Filtre">
      {options.map(([key, label]) => (
        <button key={key || 'all'} type="button" className={`chip ${value === key ? 'is-active' : ''}`} onClick={() => onChange(key)}>
          {label}
        </button>
      ))}
    </nav>
  )
}

function TotalNote({ page }) {
  return page.totalElements > page.content.length ? (
    <p className="muted table-note">
      Son {page.content.length} kayıt gösteriliyor (toplam {page.totalElements}).
    </p>
  ) : null
}
