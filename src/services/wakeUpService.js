import apiClient from './api'

/**
 * Service to wake up the backend before making auth requests.
 * This is particularly useful for deployments where the backend may be sleeping
 * (e.g., Render free tier) and needs time to spin up.
 */
class WakeUpService {
  constructor() {
    this.maxRetries = 5
    this.initialDelay = 1000 // 1 second
    this.maxDelay = 10000 // 10 seconds
    this.timeout = 30000 // 30 seconds total timeout
  }

  /**
   * Calculate delay with exponential backoff
   * @param {number} attempt - Current attempt number (0-based)
   * @returns {number} Delay in milliseconds
   */
  getDelay(attempt) {
    const delay = Math.min(this.initialDelay * Math.pow(2, attempt), this.maxDelay)
    // Add some jitter to avoid thundering herd
    return delay + Math.random() * 500
  }

  /**
   * Wake up the backend by pinging the health endpoint
   * @returns {Promise<void>} Resolves when backend is ready
   * @throws {Error} If backend doesn't wake up within timeout
   */
  async wakeUp() {
    // Skip wake-up for localhost since backend is always running
    const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'
    if (API_BASE_URL.includes('localhost') || API_BASE_URL.includes('127.0.0.1')) {
      return
    }

    const startTime = Date.now()

    for (let attempt = 0; attempt < this.maxRetries; attempt++) {
      // Check if we've exceeded the total timeout
      if (Date.now() - startTime > this.timeout) {
        throw new Error('Backend wake-up timeout. Please try again.')
      }

      try {
        // Try to ping the health endpoint
        const response = await apiClient.get('/health', {
          timeout: 5000, // 5 second timeout for each health check
        })

        if (response.data?.status === 'UP') {
          // Backend is ready!
          return
        }
      } catch (error) {
        // If this is not the last attempt, wait and retry
        if (attempt < this.maxRetries - 1) {
          const delay = this.getDelay(attempt)
          await new Promise((resolve) => setTimeout(resolve, delay))
          continue
        }

        // Last attempt failed
        if (error.code === 'ECONNABORTED' || error.code === 'ETIMEDOUT') {
          throw new Error('Backend is taking too long to respond. Please try again.')
        } else if (error.response) {
          throw new Error(`Backend returned error: ${error.response.status}`)
        } else if (error.request) {
          throw new Error('Unable to reach the backend. Please check your connection.')
        } else {
          throw new Error('An unexpected error occurred while waking up the backend.')
        }
      }
    }

    throw new Error('Backend wake-up failed after maximum retries. Please try again.')
  }

  /**
   * Wake up the backend with a callback for progress updates
   * @param {Function} onProgress - Callback function (attempt, maxRetries)
   * @returns {Promise<void>}
   */
  async wakeUpWithProgress(onProgress) {
    // Skip wake-up for localhost since backend is always running
    const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'
    if (API_BASE_URL.includes('localhost') || API_BASE_URL.includes('127.0.0.1')) {
      return
    }

    const startTime = Date.now()

    for (let attempt = 0; attempt < this.maxRetries; attempt++) {
      if (Date.now() - startTime > this.timeout) {
        throw new Error('Backend wake-up timeout. Please try again.')
      }

      if (onProgress) {
        onProgress(attempt + 1, this.maxRetries)
      }

      try {
        const response = await apiClient.get('/health', {
          timeout: 5000,
        })

        if (response.data?.status === 'UP') {
          return
        }
      } catch (error) {
        if (attempt < this.maxRetries - 1) {
          const delay = this.getDelay(attempt)
          await new Promise((resolve) => setTimeout(resolve, delay))
          continue
        }

        if (error.code === 'ECONNABORTED' || error.code === 'ETIMEDOUT') {
          throw new Error('Backend is taking too long to respond. Please try again.')
        } else if (error.response) {
          throw new Error(`Backend returned error: ${error.response.status}`)
        } else if (error.request) {
          throw new Error('Unable to reach the backend. Please check your connection.')
        } else {
          throw new Error('An unexpected error occurred while waking up the backend.')
        }
      }
    }

    throw new Error('Backend wake-up failed after maximum retries. Please try again.')
  }
}

// Export a singleton instance
export default new WakeUpService()
