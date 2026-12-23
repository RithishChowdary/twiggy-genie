import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from 'react'
import { ApiError, getStoredToken, setStoredToken, setUnauthorizedHandler } from '../api/client'
import { authApi } from '../api/services'
import type { LoginRequest, RegisterRequest, UserMeResponse } from '../api/types'

interface AuthContextValue {
  user: UserMeResponse | null
  token: string | null
  loading: boolean
  sessionNotice: string | null
  clearSessionNotice: () => void
  login: (payload: LoginRequest) => Promise<void>
  register: (payload: RegisterRequest) => Promise<void>
  logout: () => void
  refreshUser: () => Promise<void>
}

const AuthContext = createContext<AuthContextValue | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(() => getStoredToken())
  const [user, setUser] = useState<UserMeResponse | null>(null)
  const [loading, setLoading] = useState<boolean>(() => Boolean(getStoredToken()))
  const [sessionNotice, setSessionNotice] = useState<string | null>(null)

  const clearSession = useCallback((notice?: string) => {
    setStoredToken(null)
    setToken(null)
    setUser(null)
    setLoading(false)
    if (notice) {
      setSessionNotice(notice)
    }
  }, [])

  useEffect(() => {
    setUnauthorizedHandler(() => {
      clearSession('Your session has expired. Please sign in again.')
    })
    return () => setUnauthorizedHandler(null)
  }, [clearSession])

  const loadUser = useCallback(async () => {
    const activeToken = getStoredToken()
    if (!activeToken) {
      setUser(null)
      setLoading(false)
      return
    }
    setLoading(true)
    try {
      const profile = await authApi.me()
      setUser(profile)
      setToken(activeToken)
    } catch (error) {
      if (error instanceof ApiError && (error.status === 401 || error.status === 404)) {
        clearSession('Please sign in to continue.')
      } else {
        setUser(null)
      }
    } finally {
      setLoading(false)
    }
  }, [clearSession])

  useEffect(() => {
    if (token) {
      void loadUser()
    } else {
      setLoading(false)
    }
    // run on initial mount when token exists
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const login = useCallback(async (payload: LoginRequest) => {
    const { token: nextToken } = await authApi.login(payload)
    setStoredToken(nextToken)
    setToken(nextToken)
    setSessionNotice(null)
    const profile = await authApi.me()
    setUser(profile)
  }, [])

  const register = useCallback(async (payload: RegisterRequest) => {
    const { token: nextToken } = await authApi.register(payload)
    setStoredToken(nextToken)
    setToken(nextToken)
    setSessionNotice(null)
    const profile = await authApi.me()
    setUser(profile)
  }, [])

  const logout = useCallback(() => {
    setSessionNotice(null)
    clearSession()
  }, [clearSession])

  const clearSessionNotice = useCallback(() => setSessionNotice(null), [])

  const value = useMemo(
    () => ({
      user,
      token,
      loading,
      sessionNotice,
      clearSessionNotice,
      login,
      register,
      logout,
      refreshUser: loadUser,
    }),
    [user, token, loading, sessionNotice, clearSessionNotice, login, register, logout, loadUser]
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
