import React, { createContext, useContext, useState, useEffect } from 'react'
import authService from '../services/authService'

const AuthContext = createContext(null)

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null)
  const [isAuthenticated, setIsAuthenticated] = useState(false)
  const [isLoading, setIsLoading] = useState(true)

  useEffect(() => {
    checkAuth()
  }, [])

  const checkAuth = async () => {
    try {
      // For Spring Boot cookie-based authentication with HttpOnly cookies,
      // the backend validates JWT tokens via cookies.
      // We simply check if the current session is valid by calling getCurrentUser.
      const userData = await authService.getCurrentUser()
      setUser(userData)
      setIsAuthenticated(true)
    } catch (error) {
      console.error('Auth check failed:', error)
      // For cookie-based auth, localStorage should not store tokens.
      // The backend handles session management via HttpOnly cookies.
      // Commented out localStorage operations as we transition to cookie-based auth.
      // localStorage.removeItem('token')
      // localStorage.removeItem('user')
    } finally {
      setIsLoading(false)
    }
  }

  const login = async (email, password) => {
    const data = await authService.login(email, password)
    // For Spring Boot cookie-based authentication with HttpOnly cookies,
    // the backend sets the JWT token in an HttpOnly cookie.
    // We do not store tokens in localStorage for security.
    // Commented out localStorage operations as we transition to cookie-based auth.
    // localStorage.setItem('token', data.token)
    // localStorage.setItem('user', JSON.stringify(data.user))
    setUser(data.user)
    setIsAuthenticated(true)
    return data
  }

  const register = async (fullName, email, password) => {
    const data = await authService.register(fullName, email, password)
    return data
  }

  const logout = async () => {
    await authService.logout()
    setUser(null)
    setIsAuthenticated(false)
    // For cookie-based auth, the backend handles session invalidation via cookies.
    // localStorage cleanup is not needed as we don't store tokens there.
  }

  const value = {
    user,
    isAuthenticated,
    isLoading,
    login,
    register,
    logout,
    checkAuth,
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
