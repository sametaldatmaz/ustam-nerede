import apiClient from '../api/apiClient'

export async function fetchCategories() {
  const { data } = await apiClient.get('/categories')
  return data
}

export async function fetchCategory(id) {
  const { data } = await apiClient.get(`/categories/${id}`)
  return data
}
