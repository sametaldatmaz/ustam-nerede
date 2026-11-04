// Axios hatalarını kullanıcıya gösterilebilir tek bir biçime dönüştürür.
// Backend hata gövdesi: { status, error, message, path, timestamp, fieldErrors: { alan: mesaj } }

const STATUS_MESSAGES = {
  400: 'Gönderilen bilgiler geçersiz. Lütfen formu kontrol edin.',
  401: 'Bu işlem için giriş yapmanız gerekiyor.',
  403: 'Bu işlem için yetkiniz yok.',
  404: 'Aradığınız kayıt bulunamadı.',
  409: 'İşlem mevcut durumla çakışıyor.',
  500: 'Sunucuda beklenmeyen bir hata oluştu.',
  502: 'Sunucuya ulaşılamadı. Backend çalışmıyor olabilir.',
  503: 'Sunucu şu an hizmet veremiyor.',
  504: 'Sunucu zamanında yanıt vermedi.',
}

export class ApiError extends Error {
  constructor({ message, status = null, fieldErrors = {} }) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.fieldErrors = fieldErrors
  }
}

export function toApiError(error) {
  if (error instanceof ApiError) {
    return error
  }
  if (error?.code === 'ECONNABORTED') {
    return new ApiError({ message: 'Sunucu zamanında yanıt vermedi. Lütfen tekrar deneyin.' })
  }
  const response = error?.response
  if (!response) {
    return new ApiError({ message: 'Sunucuya ulaşılamıyor. İnternet bağlantınızı kontrol edin.' })
  }
  const { status, data } = response
  const serverMessage = typeof data?.message === 'string' && data.message.trim() ? data.message : null
  return new ApiError({
    status,
    message: serverMessage ?? STATUS_MESSAGES[status] ?? `İstek başarısız oldu (HTTP ${status}).`,
    fieldErrors: data?.fieldErrors ?? {},
  })
}
