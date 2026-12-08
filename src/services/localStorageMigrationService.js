import monitorService from './monitorService'
import {
  loadMonitors,
  clearMonitors,
} from './monitorStorageService'

/**
 * Migrates legacy localStorage monitors to the backend
 * This is a one-time migration for existing users
 */
export const migrateLocalStorageMonitors = async (userId) => {
  if (!userId) {
    console.warn('Cannot migrate: No user ID provided')
    return { success: false, migrated: 0, errors: [] }
  }

  try {
    const legacyMonitors = loadMonitors(userId)

    if (legacyMonitors.length === 0) {
      console.log('No legacy monitors to migrate')
      return { success: true, migrated: 0, errors: [] }
    }

    console.log(`Found ${legacyMonitors.length} legacy monitors to migrate`)

    let migratedCount = 0
    const errors = []

    for (const monitor of legacyMonitors) {
      try {
        // Check if monitor with this URL already exists in backend
        const existingMonitors = await monitorService.getMonitors()
        const duplicateUrl = existingMonitors.some(
          m => m.url.toLowerCase() === monitor.url.toLowerCase()
        )

        if (duplicateUrl) {
          console.log(`Skipping duplicate monitor: ${monitor.name}`)
          errors.push({
            monitorName: monitor.name,
            reason: 'Duplicate URL in backend',
          })
          continue
        }

        // Create monitor in backend
        await monitorService.createMonitor({
          name: monitor.name,
          url: monitor.url,
        })

        migratedCount++
        console.log(`Migrated monitor: ${monitor.name}`)
      } catch (err) {
        console.error(`Failed to migrate monitor: ${monitor.name}`, err)
        errors.push({
          monitorName: monitor.name,
          reason: err.message || 'Unknown error',
        })
      }
    }

    // Only clear localStorage if migration was successful
    if (migratedCount > 0 && errors.length === 0) {
      clearMonitors(userId)
      console.log('Cleared legacy localStorage monitors')
    } else if (migratedCount > 0) {
      console.warn('Migration completed with errors. Keeping localStorage data as backup.')
    }

    return {
      success: errors.length === 0,
      migrated: migratedCount,
      errors,
    }
  } catch (err) {
    console.error('Migration failed:', err)
    return {
      success: false,
      migrated: 0,
      errors: [{ reason: err.message || 'Migration failed' }],
    }
  }
}

/**
 * Checks if legacy localStorage data exists for a user
 */
export const hasLegacyData = (userId) => {
  if (!userId) {
    return false
  }

  try {
    const legacyMonitors = loadMonitors(userId)
    return legacyMonitors.length > 0
  } catch (err) {
    console.error('Error checking for legacy data:', err)
    return false
  }
}
