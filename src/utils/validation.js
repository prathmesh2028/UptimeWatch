/**
 * URL validation and normalization utilities
 */

/**
 * Validates email format
 * @param {string} email - The email to validate
 * @returns {boolean} - True if valid, false otherwise
 */
export const validateEmail = (email) => {
  if (!email || typeof email !== 'string') {
    return false
  }

  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  return emailRegex.test(email.trim())
}

/**
 * Validates password strength
 * @param {string} password - The password to validate
 * @returns {object} - { isValid: boolean, errors: string[] }
 */
export const validatePassword = (password) => {
  const errors = []

  if (!password || typeof password !== 'string') {
    errors.push('Password is required')
    return { isValid: false, errors }
  }

  if (password.length < 8) {
    errors.push('Password must be at least 8 characters')
  }

  if (!/[A-Z]/.test(password)) {
    errors.push('Password must contain at least one uppercase letter')
  }

  if (!/[a-z]/.test(password)) {
    errors.push('Password must contain at least one lowercase letter')
  }

  if (!/[0-9]/.test(password)) {
    errors.push('Password must contain at least one number')
  }

  if (!/[!@#$%^&*(),.?":{}|<>]/.test(password)) {
    errors.push('Password must contain at least one special character')
  }

  return {
    isValid: errors.length === 0,
    errors,
  }
}

/**
 * Calculates password strength (0-4)
 * @param {string} password - The password to check
 * @returns {number} - Strength score (0-4)
 */
export const calculatePasswordStrength = (password) => {
  if (!password || typeof password !== 'string') {
    return 0
  }

  let strength = 0

  if (password.length >= 8) strength++
  if (password.length >= 12) strength++
  if (/[A-Z]/.test(password) && /[a-z]/.test(password)) strength++
  if (/[0-9]/.test(password)) strength++
  if (/[!@#$%^&*(),.?":{}|<>]/.test(password)) strength++

  return Math.min(strength, 4)
}

/**
 * Validates full name
 * @param {string} fullName - The full name to validate
 * @returns {boolean} - True if valid, false otherwise
 */
export const validateFullName = (fullName) => {
  if (!fullName || typeof fullName !== 'string') {
    return false
  }

  const trimmed = fullName.trim()
  return trimmed.length >= 2 && trimmed.length <= 100
}

/**
 * Validates if a string is a properly formatted URL
 * @param {string} url - The URL to validate
 * @returns {boolean} - True if valid, false otherwise
 */
export const isValidUrl = (url) => {
  if (!url || typeof url !== 'string') {
    return false
  }

  const trimmedUrl = url.trim()

  // Reject URLs with embedded credentials
  if (trimmedUrl.includes('@') && (trimmedUrl.includes('http://') || trimmedUrl.includes('https://'))) {
    const urlObj = tryParseUrl(trimmedUrl)
    if (urlObj && (urlObj.username || urlObj.password)) {
      return false
    }
  }

  // Try to parse with a protocol
  let urlObj
  try {
    urlObj = new URL(trimmedUrl)
  } catch (e) {
    // If it fails, try adding https://
    try {
      urlObj = new URL(`https://${trimmedUrl}`)
    } catch (e2) {
      return false
    }
  }

  // Only allow http and https protocols
  if (!['http:', 'https:'].includes(urlObj.protocol)) {
    return false
  }

  // Reject javascript:, file:, data:, etc.
  const forbiddenProtocols = ['javascript:', 'file:', 'data:', 'about:', 'blob:']
  if (forbiddenProtocols.some(protocol => trimmedUrl.toLowerCase().startsWith(protocol))) {
    return false
  }

  return true
}

/**
 * Normalizes a URL by ensuring it has a protocol
 * @param {string} url - The URL to normalize
 * @returns {string} - The normalized URL with https:// protocol
 */
export const normalizeUrl = (url) => {
  if (!url || typeof url !== 'string') {
    return ''
  }

  const trimmedUrl = url.trim()

  // If it already has a protocol, return it as-is (but validate first)
  if (trimmedUrl.startsWith('http://') || trimmedUrl.startsWith('https://')) {
    try {
      const urlObj = new URL(trimmedUrl)
      return urlObj.href
    } catch (e) {
      return ''
    }
  }

  // Add https:// protocol
  try {
    const urlObj = new URL(`https://${trimmedUrl}`)
    return urlObj.href
  } catch (e) {
    return ''
  }
}

/**
 * Checks if two URLs are the same after normalization
 * @param {string} url1 - First URL
 * @param {string} url2 - Second URL
 * @returns {boolean} - True if URLs are the same
 */
export const areUrlsEqual = (url1, url2) => {
  const normalized1 = normalizeUrl(url1)
  const normalized2 = normalizeUrl(url2)
  return normalized1.toLowerCase() === normalized2.toLowerCase()
}

/**
 * Validates monitor name
 * @param {string} name - The monitor name to validate
 * @returns {object} - { isValid: boolean, error: string|null }
 */
export const validateMonitorName = (name) => {
  if (!name || typeof name !== 'string') {
    return { isValid: false, error: 'Monitor name is required' }
  }

  const trimmedName = name.trim()

  if (trimmedName.length === 0) {
    return { isValid: false, error: 'Monitor name is required' }
  }

  if (trimmedName.length > 100) {
    return { isValid: false, error: 'Monitor name must be less than 100 characters' }
  }

  return { isValid: true, error: null }
}

/**
 * Validates monitor URL
 * @param {string} url - The monitor URL to validate
 * @returns {object} - { isValid: boolean, error: string|null }
 */
export const validateMonitorUrl = (url) => {
  if (!url || typeof url !== 'string') {
    return { isValid: false, error: 'Website URL is required' }
  }

  const trimmedUrl = url.trim()

  if (trimmedUrl.length === 0) {
    return { isValid: false, error: 'Website URL is required' }
  }

  if (!isValidUrl(trimmedUrl)) {
    return { isValid: false, error: 'Please enter a valid website URL (e.g., https://example.com)' }
  }

  if (trimmedUrl.length > 500) {
    return { isValid: false, error: 'URL must be less than 500 characters' }
  }

  return { isValid: true, error: null }
}

/**
 * Helper function to try parsing a URL
 * @param {string} url - The URL to parse
 * @returns {URL|null} - The URL object or null if invalid
 */
const tryParseUrl = (url) => {
  try {
    return new URL(url)
  } catch (e) {
    return null
  }
}
