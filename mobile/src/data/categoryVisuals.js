import { normalizeText } from '../utils/text'

// Kategori adına göre ikon ve renk eşlemesi (yalnızca görsel; kategori verisi backend'den gelir).
// Eşleşmeyen yeni kategoriler genel ikonla gösterilir. icon: MaterialCommunityIcons adı.
const VISUALS = [
  { keywords: ['elektrik'], icon: 'flash', tint: '#f5a524' },
  { keywords: ['tesisat', 'su '], icon: 'water', tint: '#3b82f6' },
  { keywords: ['boya', 'badana'], icon: 'format-paint', tint: '#a855f7' },
  { keywords: ['marangoz', 'mobilya', 'ahsap'], icon: 'hammer', tint: '#b45309' },
  { keywords: ['kombi', 'dogalgaz', 'petek'], icon: 'fire', tint: '#ef4444' },
  { keywords: ['klima', 'iklimlendirme'], icon: 'snowflake', tint: '#0ea5e9' },
  { keywords: ['temizlik'], icon: 'broom', tint: '#14b8a6' },
  { keywords: ['cilingir', 'kilit'], icon: 'key-variant', tint: '#64748b' },
]

const FALLBACK = { icon: 'wrench', tint: '#14b8a6' }

export function getCategoryVisual(categoryName = '') {
  const name = `${normalizeText(categoryName)} `
  return VISUALS.find((v) => v.keywords.some((k) => name.includes(k))) ?? FALLBACK
}
