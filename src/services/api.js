import axios from 'axios'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 10000,
  withCredentials: true,
  // Spring Security's CookieCsrfTokenRepository uses these exact names.
  xsrfCookieName: 'XSRF-TOKEN',
  xsrfHeaderName: 'X-XSRF-TOKEN',
  withXSRFToken: true,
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
    // Remove automatic redirect to prevent infinite loop
    // The component will handle 401 errors appropriately
    return Promise.reject(error)
  }
)

export default apiClient
