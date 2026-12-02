import axios from 'axios'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 10000,
  withCredentials: true,
})

apiClient.interceptors.request.use(
  (config) => {
    // Note: For Spring Boot cookie-based authentication with HttpOnly cookies,
    // we use withCredentials: true. JWT tokens are managed by the backend via cookies.
    // The code below is commented out as we transition to cookie-based auth.
    // const token = localStorage.getItem('token')
    // if (token) {
    //   config.headers.Authorization = `Bearer ${token}`
    // }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // For cookie-based auth, Spring Security handles token expiration.
      // Redirect to login on 401 Unauthorized.
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export default apiClient
