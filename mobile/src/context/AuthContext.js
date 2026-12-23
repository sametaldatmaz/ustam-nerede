import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { onUnauthorized } from '../api/apiClient'
import * as authService from '../services/authService'
import { clearSession, isExpired, loadSession, saveSession, updateStoredUser } from '../storage/sessionStorage'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [state, setState] = useState({ status: 'restoring', user: null })

  const logout = useCallback(async () => {
    await clearSession()
    setState({ status: 'anonymous', user: null })
  }, [])

  const startSession = useCallback(async (auth) => {
    await saveSession({ token: auth.token, expiresAt: auth.expiresAt, user: auth.user })
    setState({ status: 'authenticated', user: auth.user })
    return auth.user
  }, [])

  const refreshUser = useCallback(async () => {
    const user = await authService.fetchMe()
    await updateStoredUser(user)
    setState((prev) => (prev.status === 'authenticated' ? { ...prev, user } : prev))
    return user
  }, [])

  useEffect(() => {
    let cancelled = false
    ;(async () => {
      const session = await loadSession()
      if (cancelled) return
      if (!session || isExpired(session)) {
        await clearSession()
        setState({ status: 'anonymous', user: null })
        return
      }
      setState({ status: 'authenticated', user: session.user })
      refreshUser().catch((error) => {
        if (!cancelled && error?.status === 401) logout()
      })
    })()
    return () => {
      cancelled = true
    }
  }, [logout, refreshUser])

  useEffect(() => onUnauthorized(() => logout()), [logout])

  const value = useMemo(
    () => ({
      user: state.user,
      status: state.status,
      isAuthenticated: state.status === 'authenticated',
      isCustomer: state.user?.role === 'CUSTOMER',
      login: async (credentials) => startSession(await authService.login(credentials)),
      register: async (form) => startSession(await authService.register(form)),
      refreshUser,
      logout,
    }),
    [state, startSession, refreshUser, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth, AuthProvider içinde kullanılmalı.')
  return context
}
