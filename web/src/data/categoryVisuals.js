import { Flame, Hammer, KeyRound, PaintRoller, Snowflake, Sparkles, Wrench, Zap, Droplets } from 'lucide-react'
import { normalizeText } from '../utils/text'

// Kategori adına göre ikon ve dekoratif görsel eşlemesi (backend kategorileri için).
// Eşleşmeyen yeni kategoriler genel ikon ve görselle gösterilir.
const VISUALS = [
  { key: 'elektrik', keywords: ['elektrik'], icon: Zap, photoId: '1758101755915-462eddc23f57', tint: '#f5a524' },
  { key: 'tesisat', keywords: ['tesisat', 'su '], icon: Droplets, photoId: '1676210134188-4c05dd172f89', tint: '#3b82f6' },
  { key: 'boya', keywords: ['boya', 'badana'], icon: PaintRoller, photoId: '1574359411659-15573a27fd0c', tint: '#a855f7' },
  { key: 'marangoz', keywords: ['marangoz', 'mobilya', 'ahsap'], icon: Hammer, photoId: '1659930087003-2d64e33181f7', tint: '#b45309' },
  { key: 'kombi', keywords: ['kombi', 'dogalgaz', 'petek'], icon: Flame, photoId: '1676210134190-3f2c0d5cf58d', tint: '#ef4444' },
  { key: 'klima', keywords: ['klima', 'iklimlendirme'], icon: Snowflake, photoId: '1762341123870-d706f257a12e', tint: '#0ea5e9' },
  { key: 'temizlik', keywords: ['temizlik'], icon: Sparkles, photoId: '1758273238415-01ec03d9ef27', tint: '#14b8a6' },
  { key: 'cilingir', keywords: ['cilingir', 'kilit'], icon: KeyRound, photoId: '1759452003649-552896c8ed63', tint: '#64748b' },
]

const FALLBACK = { key: 'genel', icon: Wrench, photoId: '1621905251189-08b45d6a269e', tint: '#14b8a6' }

export function getCategoryVisual(categoryName = '') {
  const name = `${normalizeText(categoryName)} `
  return VISUALS.find((visual) => visual.keywords.some((keyword) => name.includes(keyword))) ?? FALLBACK
}
