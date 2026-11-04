import apiClient from './apiClient'

// GET /api/providers?categoryId=&city=&page=&size=  -> PageResponse<ProviderResponse> (yalnızca onaylı ustalar)
// GET /api/providers/{id}, GET /api/providers/{id}/reviews
// GET/PUT /api/providers/me (yalnızca PROVIDER)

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

export async function fetchMyProviderProfile() {
  const { data } = await apiClient.get('/providers/me')
  return data
}

export async function updateMyProviderProfile(profile) {
  const { data } = await apiClient.put('/providers/me', profile)
  return data
}
