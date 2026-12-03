import apiClient from './api'

const authService = {
  login: async (email, password, rememberMe = false) => {
    const response = await apiClient.post('/auth/login', { email, password, rememberMe })
    return response.data
  },

  register: async (fullName, email, password) => {
    const response = await apiClient.post('/auth/register', {
      fullName,
      email,
      password,
    })
    return response.data
  },

  forgotPassword: async (email) => {
    const response = await apiClient.post('/auth/forgot-password', { email })
    return response.data
  },

  resetPassword: async (token, newPassword) => {
    const response = await apiClient.post('/auth/reset-password', {
      token,
      newPassword,
    })
    return response.data
  },

  logout: async () => {
    try {
      await apiClient.post('/auth/logout')
    } catch (error) {
      console.error('Logout error:', error)
    }
    // For Spring Boot cookie-based authentication with HttpOnly cookies,
    // the backend handles session invalidation via cookies.
    // localStorage cleanup is not needed as we don't store tokens there.
    // Commented out localStorage operations as we transition to cookie-based auth.
    // localStorage.removeItem('token')
    // localStorage.removeItem('user')
  },

  getCurrentUser: async () => {
    const response = await apiClient.get('/auth/me')
    return response.data
  },
}

export default authService
