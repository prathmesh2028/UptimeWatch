/**
 * Monitor storage service - User-specific browser-based storage
 * This is a temporary frontend solution until Supabase integration
 */

const STORAGE_VERSION = 'v1'
const STORAGE_PREFIX = 'uptimewatch:dashboard'

/**
 * Generates the storage key for a user's monitors
 * @param {string} userId - The user's UUID
 * @returns {string} - The storage key
 */
const getMonitorsKey = (userId) => {
  if (!userId) {
    throw new Error('User ID is required for monitor storage')
  }
  return `${STORAGE_PREFIX}:${STORAGE_VERSION}:${userId}:monitors`
}

/**
 * Loads monitors for a specific user from localStorage
 * @param {string} userId - The user's UUID
 * @returns {Array} - Array of monitor objects
 */
export const loadMonitors = (userId) => {
  if (!userId) {
    console.warn('Cannot load monitors: No user ID provided')
    return []
  }

  try {
    const key = getMonitorsKey(userId)
    const data = localStorage.getItem(key)

    if (!data) {
      return []
    }

    const monitors = JSON.parse(data)

    // Validate that monitors is an array
    if (!Array.isArray(monitors)) {
      console.warn('Invalid monitors data in storage, resetting')
      localStorage.removeItem(key)
      return []
    }

    // Filter out any corrupted monitor records
    const validMonitors = monitors.filter(monitor => {
      return monitor &&
             typeof monitor === 'object' &&
             monitor.id &&
             monitor.ownerId === userId &&
             monitor.name &&
             monitor.url &&
             monitor.status
    })

    // If we filtered out invalid records, update storage
    if (validMonitors.length !== monitors.length) {
      localStorage.setItem(key, JSON.stringify(validMonitors))
    }

    return validMonitors
  } catch (error) {
    console.error('Error loading monitors from storage:', error)
    return []
  }
}

/**
 * Saves monitors for a specific user to localStorage
 * @param {string} userId - The user's UUID
 * @param {Array} monitors - Array of monitor objects
 * @returns {boolean} - True if successful, false otherwise
 */
export const saveMonitors = (userId, monitors) => {
  if (!userId) {
    console.warn('Cannot save monitors: No user ID provided')
    return false
  }

  try {
    const key = getMonitorsKey(userId)
    localStorage.setItem(key, JSON.stringify(monitors))
    return true
  } catch (error) {
    console.error('Error saving monitors to storage:', error)

    // Handle quota exceeded error
    if (error.name === 'QuotaExceededError') {
      console.error('localStorage quota exceeded')
    }

    return false
  }
}

/**
 * Adds a new monitor for a specific user
 * @param {string} userId - The user's UUID
 * @param {object} monitorData - Monitor data (name, url)
 * @returns {object|null} - The created monitor object or null if failed
 */
export const addMonitor = (userId, monitorData) => {
  if (!userId) {
    console.warn('Cannot add monitor: No user ID provided')
    return null
  }

  try {
    const monitors = loadMonitors(userId)

    // Check for duplicate URL
    const existingMonitor = monitors.find(m => m.url.toLowerCase() === monitorData.url.toLowerCase())
    if (existingMonitor) {
      return null
    }

    const newMonitor = {
      id: crypto.randomUUID(),
      ownerId: userId,
      name: monitorData.name.trim(),
      url: monitorData.url.trim(),
      status: 'NOT_CHECKED',
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
    }

    monitors.push(newMonitor)
    const success = saveMonitors(userId, monitors)

    return success ? newMonitor : null
  } catch (error) {
    console.error('Error adding monitor:', error)
    return null
  }
}

/**
 * Updates an existing monitor
 * @param {string} userId - The user's UUID
 * @param {string} monitorId - The monitor's UUID
 * @param {object} updates - Updated monitor data
 * @returns {object|null} - The updated monitor object or null if failed
 */
export const updateMonitor = (userId, monitorId, updates) => {
  if (!userId || !monitorId) {
    console.warn('Cannot update monitor: Missing user ID or monitor ID')
    return null
  }

  try {
    const monitors = loadMonitors(userId)
    const monitorIndex = monitors.findIndex(m => m.id === monitorId)

    if (monitorIndex === -1) {
      return null
    }

    const updatedMonitor = {
      ...monitors[monitorIndex],
      ...updates,
      id: monitorId, // Ensure ID cannot be changed
      ownerId: userId, // Ensure owner cannot be changed
      updatedAt: new Date().toISOString(),
    }

    monitors[monitorIndex] = updatedMonitor
    const success = saveMonitors(userId, monitors)

    return success ? updatedMonitor : null
  } catch (error) {
    console.error('Error updating monitor:', error)
    return null
  }
}

/**
 * Deletes a monitor for a specific user
 * @param {string} userId - The user's UUID
 * @param {string} monitorId - The monitor's UUID
 * @returns {boolean} - True if successful, false otherwise
 */
export const deleteMonitor = (userId, monitorId) => {
  if (!userId || !monitorId) {
    console.warn('Cannot delete monitor: Missing user ID or monitor ID')
    return false
  }

  try {
    const monitors = loadMonitors(userId)
    const filteredMonitors = monitors.filter(m => m.id !== monitorId)

    if (filteredMonitors.length === monitors.length) {
      // Monitor was not found
      return false
    }

    return saveMonitors(userId, filteredMonitors)
  } catch (error) {
    console.error('Error deleting monitor:', error)
    return false
  }
}

/**
 * Clears all monitors for a specific user
 * @param {string} userId - The user's UUID
 * @returns {boolean} - True if successful, false otherwise
 */
export const clearMonitors = (userId) => {
  if (!userId) {
    console.warn('Cannot clear monitors: No user ID provided')
    return false
  }

  try {
    const key = getMonitorsKey(userId)
    localStorage.removeItem(key)
    return true
  } catch (error) {
    console.error('Error clearing monitors:', error)
    return false
  }
}

/**
 * Gets a specific monitor by ID for a user
 * @param {string} userId - The user's UUID
 * @param {string} monitorId - The monitor's UUID
 * @returns {object|null} - The monitor object or null if not found
 */
export const getMonitorById = (userId, monitorId) => {
  if (!userId || !monitorId) {
    return null
  }

  try {
    const monitors = loadMonitors(userId)
    return monitors.find(m => m.id === monitorId) || null
  } catch (error) {
    console.error('Error getting monitor by ID:', error)
    return null
  }
}

/**
 * Checks if a URL already exists for a user
 * @param {string} userId - The user's UUID
 * @param {string} url - The URL to check
 * @param {string} excludeMonitorId - Optional monitor ID to exclude from check (for updates)
 * @returns {boolean} - True if URL exists, false otherwise
 */
export const isDuplicateUrl = (userId, url, excludeMonitorId = null) => {
  if (!userId || !url) {
    return false
  }

  try {
    const monitors = loadMonitors(userId)
    const normalizedUrl = url.toLowerCase().trim()

    return monitors.some(m => {
      if (excludeMonitorId && m.id === excludeMonitorId) {
        return false
      }
      return m.url.toLowerCase() === normalizedUrl
    })
  } catch (error) {
    console.error('Error checking duplicate URL:', error)
    return false
  }
}
