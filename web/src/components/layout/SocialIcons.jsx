// Basit sosyal medya simgeleri (lucide marka ikonlarını kaldırdığı için elle çizildi).
// Ustam Nerede'nin henüz resmi hesapları olmadığından bağlantı verilmez.
const ICONS = {
  Instagram: (
    <>
      <rect x="3" y="3" width="18" height="18" rx="5" />
      <circle cx="12" cy="12" r="4" />
      <circle cx="17.5" cy="6.5" r="1" fill="currentColor" stroke="none" />
    </>
  ),
  Facebook: <path d="M14 8h3V4h-3a4 4 0 0 0-4 4v3H7v4h3v6h4v-6h3l1-4h-4V8.5c0-.3.2-.5.5-.5Z" />,
  X: <path d="m4 4 16 16M20 4 4 20" />,
  LinkedIn: (
    <>
      <rect x="3" y="3" width="18" height="18" rx="3" />
      <path d="M8 10v7M8 7v.01M12 17v-4a2 2 0 0 1 4 0v4M12 10v7" />
    </>
  ),
  YouTube: (
    <>
      <rect x="2.5" y="5.5" width="19" height="13" rx="4" />
      <path d="m10 9.5 5 2.5-5 2.5Z" fill="currentColor" />
    </>
  ),
}

export default function SocialIcons() {
  return (
    <ul className="social-icons" aria-label="Sosyal medya (yakında)">
      {Object.entries(ICONS).map(([name, shape]) => (
        <li key={name} title={`${name} hesabımız yakında`}>
          <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-label={name} role="img">
            {shape}
          </svg>
        </li>
      ))}
    </ul>
  )
}
