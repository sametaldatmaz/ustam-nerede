const TURKISH_MAP = { ç: 'c', ğ: 'g', ı: 'i', i̇: 'i', ö: 'o', ş: 's', ü: 'u' }

/** Türkçe karakterleri sadeleştirip karşılaştırma için normalize eder ("Çilingir" -> "cilingir"). */
export function normalizeText(value = '') {
  return value
    .toLocaleLowerCase('tr-TR')
    .replace(/[çğıöşü]|i̇/g, (char) => TURKISH_MAP[char] ?? char)
    .trim()
}

export function initials(firstName = '', lastName = '') {
  return `${firstName.charAt(0)}${lastName.charAt(0)}`.toLocaleUpperCase('tr-TR')
}

export function formatRating(value) {
  return Number(value ?? 0).toLocaleString('tr-TR', { minimumFractionDigits: 1, maximumFractionDigits: 1 })
}
