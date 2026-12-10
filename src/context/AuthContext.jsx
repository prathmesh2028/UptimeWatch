import React, { createContext, useContext, useState, useEffect, useRef, useCallback } from 'react'
import authService from '../services/authService'
import wakeUpService from '../services/wakeUpService'

const AuthContext = createContext(null)

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null)
  const [isAuthenticated, setIsAuthenticated] = useState(false)
  const [isLoading, setIsLoading] = useState(true)
  const [isWakingUp, setIsWakingUp] = useState(false)
  const [authError, setAuthError] = useState(null)
  const initRef = useRef(null)

  const clearAuthState = () => {
    setUser(null)
    setIsAuthenticated(false)
  }

  const checkAuth = useCallback(async () => {
    setIsLoading(true)
    setAuthError(null)
    try {
      // Wake up the backend before checking auth
      // This is especially important for deployments where the backend may be sleeping
      try {
        await wakeUpService.wakeUp()
      } catch (wakeUpError) {
        // If wake-up fails, we still try the auth check - it might work
        console.warn('Backend wake-up failed, proceeding with auth check:', wakeUpError.message)
      }

      // Cookie-based auth: the HttpOnly JWT cookie is sent automatically
      // (withCredentials: true). Spring Security validates it and /auth/me
      // returns { authenticated: true, user: {...} }.
      const data = await authService.getCurrentUser()
      if (data?.authenticated && data?.user) {
        setUser(data.user)
        setIsAuthenticated(true)
      } else {
        clearAuthState()
      }
    } catch (error) {
      const status = error.response?.status
      if (status === 401 || status === 403) {
        // Definitive answer from the backend: no valid session.
        clearAuthState()
      } else {
        // Network failure or server error: this is NOT a logout.
        // Keep auth state untouched and surface the error so the UI can
        // offer a retry instead of silently treating the user as logged out.
        setAuthError(
          error.response
            ? `Authentication check failed (HTTP ${status})`
            : 'Unable to reach the server. Please check your connection.'
        )
      }
    } finally {
      setIsLoading(false)
    }
  }, [])

  // Run the auth check once on application startup.
  // The ref guards against React StrictMode double-invoking effects in dev.
  useEffect(() => {
    if (!initRef.current) {
      initRef.current = checkAuth()
    }
  }, [checkAuth])

  const login = async (email, password, rememberMe = false) => {
    setIsWakingUp(true)
    setAuthError(null)
    try {
      // Wake up the backend before attempting login
      await wakeUpService.wakeUp()

      const data = await authService.login(email, password, rememberMe)
      // Backend sets the JWT in an HttpOnly cookie; no token storage in JS.
      setUser(data.user)
      setIsAuthenticated(true)
      return data
    } finally {
      setIsWakingUp(false)
    }
  }

  const register = async (fullName, email, password) => {
    setIsWakingUp(true)
    setAuthError(null)
    try {
      // Wake up the backend before attempting registration
      await wakeUpService.wakeUp()

      const data = await authService.register(fullName, email, password)
      // Backend automatically authenticates after registration
      setUser(data.user)
      setIsAuthenticated(true)
      return data
    } finally {
      setIsWakingUp(false)
    }
  }

  const logout = async () => {
    await authService.logout()
    clearAuthState()
    setAuthError(null)
  }

  const updateUser = (updatedUser) => {
    setUser(updatedUser)
  }

  const value = {
    user,
    isAuthenticated,
    isLoading,
    isWakingUp,
    authError,
    login,
    register,
    logout,
    checkAuth,
    updateUser,
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export const useAuth = () => {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider')
  }
  return context
}
