import apiClient from '../api/apiClient'

// GET /api/providers?categoryId=&city=&page=&size= -> PageResponse<ProviderResponse> (yalnızca onaylı ustalar)
export async function fetchProviders({ categoryId, city, page = 0, size = 12 } = {}) {
  const { data } = await apiClient.get('/providers', {
    params: { categoryId: categoryId || undefined, city: city || undefined, page, size },
  })
  return data
}

// GET /api/providers/{id} -> ProviderResponse
export async function fetchProvider(id) {
  const { data } = await apiClient.get(`/providers/${id}`)
  return data
}

// GET /api/providers/{id}/reviews -> PageResponse<ReviewResponse>
export async function fetchProviderReviews(id, { page = 0, size = 10 } = {}) {
  const { data } = await apiClient.get(`/providers/${id}/reviews`, { params: { page, size } })
  return data
}
