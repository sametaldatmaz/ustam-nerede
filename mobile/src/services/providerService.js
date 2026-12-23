import apiClient from '../api/apiClient'

export async function fetchProviders({ categoryId, city, page = 0, size = 12 } = {}) {
  const { data } = await apiClient.get('/providers', {
    params: { categoryId: categoryId || undefined, city: city || undefined, page, size },
  })
  return data
}

export async function fetchProvider(id) {
  const { data } = await apiClient.get(`/providers/${id}`)
  return data
}

export async function fetchProviderReviews(id, { page = 0, size = 10 } = {}) {
  const { data } = await apiClient.get(`/providers/${id}/reviews`, { params: { page, size } })
  return data
}
