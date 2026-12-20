const TURKISH_MAP = { ç: 'c', ğ: 'g', ı: 'i', ö: 'o', ş: 's', ü: 'u' }

/** Türkçe karakterleri sadeleştirip karşılaştırma için normalize eder ("Çilingir" -> "cilingir"). */
export function normalizeText(value = '') {
  return value
    .toLocaleLowerCase('tr-TR')
    .normalize('NFD')
    .replace(/[̀-ͯ]/g, '')
    .replace(/[çğıöşü]/g, (char) => TURKISH_MAP[char] ?? char)
    .trim()
}

export function initials(firstName = '', lastName = '') {
  return `${firstName.charAt(0)}${lastName.charAt(0)}`.toLocaleUpperCase('tr-TR')
}

export function formatRating(value) {
  return Number(value ?? 0).toFixed(1).replace('.', ',')
}

export function fullName(person) {
  return [person?.firstName, person?.lastName].filter(Boolean).join(' ')
}
