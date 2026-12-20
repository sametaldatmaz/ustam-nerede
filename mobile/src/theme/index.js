// Ustam Nerede tasarım dili (web'deki tokens.css'ten uyarlanmıştır).
// Güven veren lacivert + enerji veren turkuaz, bol beyaz alan.
import { Platform } from 'react-native'

export const colors = {
  navy950: '#061630',
  navy900: '#0a1f3d',
  navy800: '#0f2c52',
  navy700: '#17406f',
  navy100: '#e3ebf6',

  teal600: '#0b9488',
  teal500: '#14b8a6',
  teal400: '#2dd4bf',
  teal100: '#ccf6ef',
  teal50: '#ebfbf8',

  ink: '#0f172a',
  text: '#1e293b',
  muted: '#5b6b82',
  subtle: '#94a3b8',
  line: '#e4eaf2',
  surface: '#ffffff',
  background: '#f5f8fc',

  star: '#f5a524',
  danger: '#dc3545',
  dangerSoft: '#fdecee',
  warning: '#b7791f',
  warningSoft: '#fff6e0',
  success: '#0f9d58',
  successSoft: '#e5f6ed',
  info: '#17406f',
  infoSoft: '#e3ebf6',
}

export const spacing = { xs: 4, sm: 8, md: 12, lg: 16, xl: 20, xxl: 24, xxxl: 32 }

export const radius = { sm: 10, md: 14, lg: 20, xl: 28, pill: 999 }

export const font = {
  xs: 12,
  sm: 13,
  md: 15,
  lg: 17,
  xl: 20,
  xxl: 24,
  hero: 28,
}

export const weight = { regular: '400', medium: '500', semibold: '600', bold: '700', heavy: '800' }

const shadowOf = (elevation, opacity, radiusValue, offsetY) =>
  Platform.select({
    ios: {
      shadowColor: colors.navy800,
      shadowOpacity: opacity,
      shadowRadius: radiusValue,
      shadowOffset: { width: 0, height: offsetY },
    },
    default: { elevation },
  })

export const shadow = {
  sm: shadowOf(2, 0.06, 6, 2),
  md: shadowOf(5, 0.1, 14, 6),
  lg: shadowOf(10, 0.16, 24, 12),
}
