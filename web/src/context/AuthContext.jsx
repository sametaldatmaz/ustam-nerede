import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { onUnauthorized } from '../services/apiClient'
import * as authService from '../services/authService'
import { clearSession, isExpired, readSession, writeSession } from '../services/tokenStorage'

const AuthContext = createContext(null)

/**
 * Oturum yönetimi. JWT tarayıcıda saklanır; sayfa yenilendiğinde token süresi dolmamışsa
 * /api/users/me ile backend'den doğrulanır (hesap kapatıldıysa oturum düşer).
 * status: 'loading' | 'authenticated' | 'anonymous'
 */
export function AuthProvider({ children }) {
  const [state, setState] = useState(() => {
    const session = readSession()
    if (!session || isExpired(session)) {
      clearSession()
      return { status: 'anonymous', user: null }
    }
    return { status: 'loading', user: session.user }
  })

  const logout = useCallback(() => {
    clearSession()
    setState({ status: 'anonymous', user: null })
  }, [])

  const startSession = useCallback((auth) => {
    writeSession({ token: auth.token, expiresAt: auth.expiresAt, user: auth.user })
    setState({ status: 'authenticated', user: auth.user })
    return auth.user
  }, [])

  // Sayfa açılışında saklı oturumu backend'le doğrula.
  useEffect(() => {
    if (state.status !== 'loading') return undefined
    let cancelled = false
    authService
      .fetchMe()
      .then((user) => {
        if (cancelled) return
        const session = readSession()
        writeSession({ ...session, user })
        setState({ status: 'authenticated', user })
      })
      .catch(() => {
        if (!cancelled) logout()
      })
    return () => {
      cancelled = true
    }
  }, [state.status, logout])

  // Herhangi bir istekte 401 gelirse (süre doldu vb.) oturumu kapat.
  useEffect(() => onUnauthorized(() => logout()), [logout])

  const value = useMemo(
    () => ({
      user: state.user,
      status: state.status,
      isAuthenticated: state.status === 'authenticated',
      hasRole: (...roles) => state.status === 'authenticated' && roles.includes(state.user?.role),
      login: async (credentials) => startSession(await authService.login(credentials)),
      register: async (form) => startSession(await authService.register(form)),
      logout,
    }),
    [state, startSession, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

// eslint-disable-next-line react/only-export-components
export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth, AuthProvider içinde kullanılmalı.')
  return context
}
