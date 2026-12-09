import { useState, useEffect, useCallback } from 'react'
import { useAuth } from '../context/AuthContext'
import activityService from '../services/activityService'

/**
 * Custom hook for managing recent activity
 */
export const useRecentActivity = () => {
  const { user } = useAuth()
  const [activities, setActivities] = useState([])
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState(null)

  // Load activities when user changes
  useEffect(() => {
    if (!user?.id) {
      setActivities([])
      setIsLoading(false)
      setError(null)
      return
    }

    setIsLoading(true)
    setError(null)

    const fetchActivities = async () => {
      try {
        const data = await activityService.getRecentActivity(20)
        setActivities(data)
      } catch (err) {
        console.error('Error loading activities:', err)
        setError('Failed to load activities')
      } finally {
        setIsLoading(false)
      }
    }

    fetchActivities()
  }, [user?.id])

  /**
   * Refresh activities from backend
   */
  const refreshActivities = useCallback(async () => {
    if (!user?.id) {
      setActivities([])
      return
    }

    try {
      const data = await activityService.getRecentActivity(20)
      setActivities(data)
    } catch (err) {
      console.error('Error refreshing activities:', err)
      setError('Failed to refresh activities')
    }
  }, [user?.id])

  /**
   * Record a monitor added activity (now handled by backend)
   * This is a no-op as activities are recorded server-side
   */
  const addMonitorActivity = useCallback(async (monitorName, monitorId) => {
    // Activities are now recorded by the backend
    // Refresh the activity list to get the new entry
    await refreshActivities()
  }, [refreshActivities])

  /**
   * Record a monitor deleted activity (now handled by backend)
   */
  const deleteMonitorActivity = useCallback(async (monitorName, monitorId) => {
    // Activities are now recorded by the backend
    // Refresh the activity list to get the new entry
    await refreshActivities()
  }, [refreshActivities])

  /**
   * Record a monitor updated activity (now handled by backend)
   */
  const updateMonitorActivity = useCallback(async (monitorName, monitorId) => {
    // Activities are now recorded by the backend
    // Refresh the activity list to get the new entry
    await refreshActivities()
  }, [refreshActivities])

  /**
   * Refresh activities after monitoring state changes
   */
  const refreshAfterMonitoring = useCallback(async () => {
    await refreshActivities()
  }, [refreshActivities])

  /**
   * Clear all activity for the current user
   */
  const clearActivity = useCallback(async () => {
    if (!user?.id) {
      throw new Error('User not authenticated')
    }

    try {
      const response = await activityService.clearActivity()
      // Clear the local activity list
      setActivities([])
      return response
    } catch (err) {
      console.error('Error clearing activities:', err)
      throw err
    }
  }, [user?.id])

  return {
    activities,
    isLoading,
    error,
    refreshActivities,
    addMonitorActivity,
    deleteMonitorActivity,
    updateMonitorActivity,
    refreshAfterMonitoring,
    clearActivity,
    totalCount: activities.length,
  }
}
