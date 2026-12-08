/**
 * Activity storage service - User-specific browser-based storage
 * This is a temporary frontend solution until Supabase integration
 */

const STORAGE_VERSION = 'v1'
const STORAGE_PREFIX = 'uptimewatch:dashboard'
const MAX_ACTIVITIES = 20

/**
 * Activity types
 */
export const ACTIVITY_TYPES = {
  MONITOR_ADDED: 'MONITOR_ADDED',
  MONITOR_DELETED: 'MONITOR_DELETED',
  MONITOR_UPDATED: 'MONITOR_UPDATED',
}

/**
 * Generates the storage key for a user's activities
 * @param {string} userId - The user's UUID
 * @returns {string} - The storage key
 */
const getActivitiesKey = (userId) => {
  if (!userId) {
    throw new Error('User ID is required for activity storage')
  }
  return `${STORAGE_PREFIX}:${STORAGE_VERSION}:${userId}:activity`
}

/**
 * Loads activities for a specific user from localStorage
 * @param {string} userId - The user's UUID
 * @returns {Array} - Array of activity objects
 */
export const loadActivities = (userId) => {
  if (!userId) {
    console.warn('Cannot load activities: No user ID provided')
    return []
  }

  try {
    const key = getActivitiesKey(userId)
    const data = localStorage.getItem(key)

    if (!data) {
      return []
    }

    const activities = JSON.parse(data)

    // Validate that activities is an array
    if (!Array.isArray(activities)) {
      console.warn('Invalid activities data in storage, resetting')
      localStorage.removeItem(key)
      return []
    }

    // Filter out any corrupted activity records
    const validActivities = activities.filter(activity => {
      return activity &&
             typeof activity === 'object' &&
             activity.id &&
             activity.ownerId === userId &&
             activity.type &&
             activity.message &&
             activity.createdAt
    })

    // If we filtered out invalid records, update storage
    if (validActivities.length !== activities.length) {
      localStorage.setItem(key, JSON.stringify(validActivities))
    }

    // Sort by createdAt descending (newest first)
    return validActivities.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
  } catch (error) {
    console.error('Error loading activities from storage:', error)
    return []
  }
}

/**
 * Saves activities for a specific user to localStorage
 * @param {string} userId - The user's UUID
 * @param {Array} activities - Array of activity objects
 * @returns {boolean} - True if successful, false otherwise
 */
export const saveActivities = (userId, activities) => {
  if (!userId) {
    console.warn('Cannot save activities: No user ID provided')
    return false
  }

  try {
    const key = getActivitiesKey(userId)

    // Keep only the latest MAX_ACTIVITIES
    const trimmedActivities = activities.slice(0, MAX_ACTIVITIES)

    localStorage.setItem(key, JSON.stringify(trimmedActivities))
    return true
  } catch (error) {
    console.error('Error saving activities to storage:', error)

    // Handle quota exceeded error
    if (error.name === 'QuotaExceededError') {
      console.error('localStorage quota exceeded')
    }

    return false
  }
}

/**
 * Adds a new activity for a specific user
 * @param {string} userId - The user's UUID
 * @param {string} type - Activity type (from ACTIVITY_TYPES)
 * @param {string} message - Activity message
 * @param {string} monitorId - Optional associated monitor ID
 * @returns {object|null} - The created activity object or null if failed
 */
export const addActivity = (userId, type, message, monitorId = null) => {
  if (!userId) {
    console.warn('Cannot add activity: No user ID provided')
    return null
  }

  try {
    const activities = loadActivities(userId)

    const newActivity = {
      id: crypto.randomUUID(),
      ownerId: userId,
      type,
      message,
      monitorId,
      createdAt: new Date().toISOString(),
    }

    // Add to beginning of array (newest first)
    activities.unshift(newActivity)

    const success = saveActivities(userId, activities)

    return success ? newActivity : null
  } catch (error) {
    console.error('Error adding activity:', error)
    return null
  }
}

/**
 * Records a monitor added activity
 * @param {string} userId - The user's UUID
 * @param {string} monitorName - The monitor name
 * @param {string} monitorId - The monitor's UUID
 * @returns {object|null} - The created activity object or null if failed
 */
export const recordMonitorAdded = (userId, monitorName, monitorId) => {
  return addActivity(
    userId,
    ACTIVITY_TYPES.MONITOR_ADDED,
    `Added monitor: ${monitorName}`,
    monitorId
  )
}

/**
 * Records a monitor deleted activity
 * @param {string} userId - The user's UUID
 * @param {string} monitorName - The monitor name
 * @param {string} monitorId - The monitor's UUID
 * @returns {object|null} - The created activity object or null if failed
 */
export const recordMonitorDeleted = (userId, monitorName, monitorId) => {
  return addActivity(
    userId,
    ACTIVITY_TYPES.MONITOR_DELETED,
    `Deleted monitor: ${monitorName}`,
    monitorId
  )
}

/**
 * Records a monitor updated activity
 * @param {string} userId - The user's UUID
 * @param {string} monitorName - The monitor name
 * @param {string} monitorId - The monitor's UUID
 * @returns {object|null} - The created activity object or null if failed
 */
export const recordMonitorUpdated = (userId, monitorName, monitorId) => {
  return addActivity(
    userId,
    ACTIVITY_TYPES.MONITOR_UPDATED,
    `Updated monitor: ${monitorName}`,
    monitorId
  )
}

/**
 * Clears all activities for a specific user
 * @param {string} userId - The user's UUID
 * @returns {boolean} - True if successful, false otherwise
 */
export const clearActivities = (userId) => {
  if (!userId) {
    console.warn('Cannot clear activities: No user ID provided')
    return false
  }

  try {
    const key = getActivitiesKey(userId)
    localStorage.removeItem(key)
    return true
  } catch (error) {
    console.error('Error clearing activities:', error)
    return false
  }
}
