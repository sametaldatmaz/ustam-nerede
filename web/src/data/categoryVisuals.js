import { Flame, Hammer, KeyRound, PaintRoller, Snowflake, Sparkles, Wrench, Zap, Droplets } from 'lucide-react'
import { normalizeText } from '../utils/text'

const VISUALS = [
  { key: 'elektrik', keywords: ['elektrik'], icon: Zap },
  { key: 'tesisat', keywords: ['tesisat', 'su '], icon: Droplets },
  { key: 'boya', keywords: ['boya', 'badana'], icon: PaintRoller },
  { key: 'marangoz', keywords: ['marangoz', 'mobilya', 'ahsap'], icon: Hammer },
  { key: 'kombi', keywords: ['kombi', 'dogalgaz', 'petek'], icon: Flame },
  { key: 'klima', keywords: ['klima', 'iklimlendirme'], icon: Snowflake },
  { key: 'temizlik', keywords: ['temizlik'], icon: Sparkles },
  { key: 'cilingir', keywords: ['cilingir', 'kilit'], icon: KeyRound },
]

const FALLBACK = { key: 'genel', icon: Wrench }

export function getCategoryVisual(categoryName = '') {
  const name = `${normalizeText(categoryName)} `
  return VISUALS.find((visual) => visual.keywords.some((keyword) => name.includes(keyword))) ?? FALLBACK
}
