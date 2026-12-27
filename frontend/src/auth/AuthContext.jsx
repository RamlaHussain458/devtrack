import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { useQueryClient } from '@tanstack/react-query'
import * as authApi from '../api/auth'
import { refreshSession } from '../api/client'
import { UNAUTHORIZED_EVENT, clearSession, setSession } from '../api/session'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const queryClient = useQueryClient()
  const [state, setState] = useState({ status: 'loading', session: null })

  const signedOut = useCallback(() => {
    clearSession()
    setState({ status: 'anonymous', session: null })
    queryClient.clear()
  }, [queryClient])

  // On every page load, ask whether the refresh cookie still gives us a session
  useEffect(() => {
    let active = true
    refreshSession()
      .then((session) => active && setState({ status: 'authenticated', session }))
      .catch(() => active && setState({ status: 'anonymous', session: null }))
    return () => {
      active = false
    }
  }, [])

  // The API client sends this event when a session can no longer be renewed
  useEffect(() => {
    window.addEventListener(UNAUTHORIZED_EVENT, signedOut)
    return () => window.removeEventListener(UNAUTHORIZED_EVENT, signedOut)
  }, [signedOut])

  const start = useCallback(async (action, credentials) => {
    const session = await action(credentials)
    setSession(session)
    setState({ status: 'authenticated', session })
  }, [])

  const logout = useCallback(async () => {
    try {
      await authApi.logout()
    } catch {
      // the local session is cleared even if the server could not be reached
    }
    signedOut()
  }, [signedOut])

  const value = useMemo(
    () => ({
      status: state.status,
      session: state.session,
      login: (credentials) => start(authApi.login, credentials),
      register: (credentials) => start(authApi.register, credentials),
      logout,
    }),
    [state, start, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth must be used inside AuthProvider')
  return context
}