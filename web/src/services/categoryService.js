import apiClient from './apiClient'

// GET /api/categories, GET /api/categories/{id} (herkese açık)
// POST/PUT/DELETE /api/categories (yalnızca ADMIN)

export async function fetchCategories() {
  const { data } = await apiClient.get('/categories')
  return data
}

export async function fetchCategory(id) {
  const { data } = await apiClient.get(`/categories/${id}`)
  return data
}

export async function createCategory(category) {
  const { data } = await apiClient.post('/categories', category)
  return data
}

export async function updateCategory(id, category) {
  const { data } = await apiClient.put(`/categories/${id}`, category)
  return data
}

/** Backend kategoriyi silmez, pasifleştirir (geçmiş randevular korunur). */
export async function deleteCategory(id) {
  await apiClient.delete(`/categories/${id}`)
}
