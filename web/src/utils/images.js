// Unsplash görsellerini istenen boyutta ve sıkıştırılmış biçimde ister.
// Görseller Unsplash lisansıyla ücretsizdir; sitede "temsili görsel" olarak kullanılır.
export function unsplash(photoId, { width = 800, height, quality = 70 } = {}) {
  const params = new URLSearchParams({ auto: 'format', fit: 'crop', w: String(width), q: String(quality) })
  if (height) params.set('h', String(height))
  return `https://images.unsplash.com/photo-${photoId}?${params}`
}
