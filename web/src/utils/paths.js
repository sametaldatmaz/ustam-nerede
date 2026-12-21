// Uygulamadaki tüm sayfa adresleri tek yerden yönetilir.
export const PATHS = {
  home: '/',
  howItWorks: '/#nasil-calisir',
  categories: '/kategoriler',
  providers: '/ustalar',
  login: '/giris',
  register: '/kayit',
  myBookings: '/randevularim',
  providerPanel: '/usta-paneli',
  admin: '/yonetim',
  about: '/hakkimizda',
  contact: '/iletisim',
  terms: '/kullanim-kosullari',
  privacy: '/gizlilik',
  paymentResult: '/odeme-sonuc',
}

export const providerDetailPath = (id) => `/ustalar/${encodeURIComponent(id)}`

/** Ödeme sayfası: type 'deposit' (kapora) veya 'remaining' (kalan tutar). */
export const paymentPath = (bookingId, type = 'deposit') =>
  `/odeme/${encodeURIComponent(bookingId)}?tur=${type === 'deposit' ? 'kapora' : 'kalan'}`

export const bookingPath = (providerId) => `/randevu/${encodeURIComponent(providerId)}`

/** Usta listesi adresi; boş filtreler adrese eklenmez. */
export function providerListPath({ categoryId, city } = {}) {
  const params = new URLSearchParams()
  if (categoryId) params.set('kategori', categoryId)
  if (city) params.set('il', city)
  const query = params.toString()
  return query ? `${PATHS.providers}?${query}` : PATHS.providers
}

/** Girişten sonra kullanıcının rolüne göre açılacak sayfa. */
export function homePathFor(user) {
  switch (user?.role) {
    case 'ADMIN':
      return PATHS.admin
    case 'PROVIDER':
      return PATHS.providerPanel
    case 'CUSTOMER':
      return PATHS.myBookings
    default:
      return PATHS.home
  }
}

/** "?yonlendir=..." yalnızca site içi adres olabilir (açık yönlendirme engeli). */
export function safeRedirect(value) {
  return value && value.startsWith('/') && !value.startsWith('//') ? value : null
}
