/**
 * Date formatting utilities
 */

/**
 * Formats an ISO date string to a readable date
 * @param {string} isoString - ISO date string
 * @returns {string} - Formatted date string
 */
export const formatDate = (isoString) => {
  if (!isoString) return ''

  const date = new Date(isoString)
  if (isNaN(date.getTime())) return ''

  return date.toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  })
}

/**
 * Formats an ISO date string to a readable date and time
 * @param {string} isoString - ISO date string
 * @returns {string} - Formatted date and time string
 */
export const formatDateTime = (isoString) => {
  if (!isoString) return ''

  const date = new Date(isoString)
  if (isNaN(date.getTime())) return ''

  return date.toLocaleString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

/**
 * Returns a relative time string (e.g., "2 minutes ago", "1 hour ago")
 * @param {string} isoString - ISO date string
 * @returns {string} - Relative time string
 */
export const getRelativeTime = (isoString) => {
  if (!isoString) return ''

  const date = new Date(isoString)
  if (isNaN(date.getTime())) return ''

  const now = new Date()
  const diffMs = now - date
  const diffSecs = Math.floor(diffMs / 1000)
  const diffMins = Math.floor(diffSecs / 60)
  const diffHours = Math.floor(diffMins / 60)
  const diffDays = Math.floor(diffHours / 24)

  if (diffSecs < 60) {
    return 'just now'
  } else if (diffMins < 60) {
    return `${diffMins} minute${diffMins > 1 ? 's' : ''} ago`
  } else if (diffHours < 24) {
    return `${diffHours} hour${diffHours > 1 ? 's' : ''} ago`
  } else if (diffDays < 7) {
    return `${diffDays} day${diffDays > 1 ? 's' : ''} ago`
  } else {
    return formatDate(isoString)
  }
}

/**
 * Returns the current ISO timestamp
 * @returns {string} - Current ISO timestamp
 */
export const getCurrentTimestamp = () => {
  return new Date().toISOString()
}
