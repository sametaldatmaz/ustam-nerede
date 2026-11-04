import { useCallback, useEffect, useState } from 'react'
import { toApiError } from '../utils/apiError'

/**
 * Bir async fonksiyonu çalıştırır ve yüklenme / hata / veri durumlarını yönetir.
 * deps değiştiğinde yeniden çalışır; reload() ile elle tetiklenebilir.
 *
 *   const { data, loading, error, reload } = useAsync(() => categoryService.list(), [])
 */
export function useAsync(asyncFn, deps = []) {
  const [state, setState] = useState({ data: null, loading: true, error: null })
  const [reloadKey, setReloadKey] = useState(0)

  useEffect(() => {
    let cancelled = false
    setState((previous) => ({ ...previous, loading: true, error: null }))

    asyncFn()
      .then((data) => {
        if (!cancelled) setState({ data, loading: false, error: null })
      })
      .catch((error) => {
        if (!cancelled) setState({ data: null, loading: false, error: toApiError(error) })
      })

    return () => {
      cancelled = true
    }
    // asyncFn her render'da yeni oluşur; yeniden çalışma kararını çağıranın deps'i verir.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [...deps, reloadKey])

  const reload = useCallback(() => setReloadKey((key) => key + 1), [])

  return { ...state, reload }
}
