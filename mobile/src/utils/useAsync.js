import { useCallback, useEffect, useRef, useState } from 'react'

/**
 * Bir API çağrısının yükleniyor / veri / hata durumunu yönetir.
 * reload() ile tekrar çağrılır; refreshing pull-to-refresh içindir.
 */
export default function useAsync(fn, deps = []) {
  const [state, setState] = useState({ loading: true, refreshing: false, data: null, error: null })
  const mounted = useRef(true)
  const fnRef = useRef(fn)
  fnRef.current = fn

  const run = useCallback(async (mode = 'load') => {
    setState((s) => ({ ...s, loading: mode === 'load', refreshing: mode === 'refresh', error: null }))
    try {
      const data = await fnRef.current()
      if (mounted.current) setState({ loading: false, refreshing: false, data, error: null })
    } catch (error) {
      if (mounted.current) setState((s) => ({ ...s, loading: false, refreshing: false, error }))
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, deps)

  useEffect(() => {
    mounted.current = true
    run('load')
    return () => {
      mounted.current = false
    }
  }, [run])

  return {
    ...state,
    reload: () => run('load'),
    refresh: () => run('refresh'),
    silentReload: () => run('silent'),
  }
}
