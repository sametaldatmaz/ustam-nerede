import apiClient from '../api/apiClient'

// GET /api/categories -> CategoryResponse[] (yalnızca aktif kategoriler, herkese açık)
export async function fetchCategories() {
  const { data } = await apiClient.get('/categories')
  return data
}

// GET /api/categories/{id}
export async function fetchCategory(id) {
  const { data } = await apiClient.get(`/categories/${id}`)
  return data
}
