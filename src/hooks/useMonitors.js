import { useState, useEffect, useCallback } from 'react'
import { useAuth } from '../context/AuthContext'
import monitorService from '../services/monitorService'

/**
 * Custom hook for managing monitors
 */
export const useMonitors = () => {
  const { user } = useAuth()
  const [monitors, setMonitors] = useState([])
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState(null)

  // Load monitors when user changes
  useEffect(() => {
    if (!user?.id) {
      setMonitors([])
      setIsLoading(false)
      setError(null)
      return
    }

    setIsLoading(true)
    setError(null)

    const fetchMonitors = async () => {
      try {
        const data = await monitorService.getMonitors()
        setMonitors(data)
      } catch (err) {
        console.error('Error loading monitors:', err)
        setError('Failed to load monitors')
      } finally {
        setIsLoading(false)
      }
    }

    fetchMonitors()

    // Poll for updates every 30 seconds to keep "Last check" times current
    const intervalId = setInterval(fetchMonitors, 30000)

    return () => clearInterval(intervalId)
  }, [user?.id])

  /**
   * Add a new monitor
   */
  const addMonitor = useCallback(async (monitorData) => {
    if (!user?.id) {
      throw new Error('User not authenticated')
    }

    setError(null)

    try {
      const newMonitor = await monitorService.createMonitor(monitorData)
      setMonitors(prev => [...prev, newMonitor])
      return newMonitor
    } catch (err) {
      // Extract detailed validation errors if available
      let errorMessage = err.message || 'Failed to add monitor'
      if (err.response?.data?.errors && Array.isArray(err.response.data.errors)) {
        errorMessage = err.response.data.errors.join(', ')
      } else if (err.response?.data?.message) {
        errorMessage = err.response.data.message
      }
      setError(errorMessage)
      throw new Error(errorMessage)
    }
  }, [user?.id])

  /**
   * Update an existing monitor
   */
  const updateMonitor = useCallback(async (monitorId, updates) => {
    if (!user?.id) {
      throw new Error('User not authenticated')
    }

    setError(null)

    try {
      const updatedMonitor = await monitorService.updateMonitor(monitorId, updates)
      setMonitors(prev =>
        prev.map(m => (m.id === monitorId ? updatedMonitor : m))
      )
      return updatedMonitor
    } catch (err) {
      let errorMessage = err.message || 'Failed to update monitor'
      if (err.response?.data?.errors && Array.isArray(err.response.data.errors)) {
        errorMessage = err.response.data.errors.join(', ')
      } else if (err.response?.data?.message) {
        errorMessage = err.response.data.message
      }
      setError(errorMessage)
      throw new Error(errorMessage)
    }
  }, [user?.id])

  /**
   * Delete a monitor
   */
  const deleteMonitor = useCallback(async (monitorId) => {
    if (!user?.id) {
      throw new Error('User not authenticated')
    }

    setError(null)

    try {
      await monitorService.deleteMonitor(monitorId)
      setMonitors(prev => prev.filter(m => m.id !== monitorId))
      return true
    } catch (err) {
      let errorMessage = err.message || 'Failed to delete monitor'
      if (err.response?.data?.errors && Array.isArray(err.response.data.errors)) {
        errorMessage = err.response.data.errors.join(', ')
      } else if (err.response?.data?.message) {
        errorMessage = err.response.data.message
      }
      setError(errorMessage)
      throw new Error(errorMessage)
    }
  }, [user?.id])

  /**
   * Pause a monitor
   */
  const pauseMonitor = useCallback(async (monitorId) => {
    if (!user?.id) {
      throw new Error('User not authenticated')
    }

    setError(null)

    try {
      const updatedMonitor = await monitorService.pauseMonitor(monitorId)
      setMonitors(prev =>
        prev.map(m => (m.id === monitorId ? updatedMonitor : m))
      )
      return updatedMonitor
    } catch (err) {
      let errorMessage = err.message || 'Failed to pause monitor'
      if (err.response?.data?.message) {
        errorMessage = err.response.data.message
      }
      setError(errorMessage)
      throw new Error(errorMessage)
    }
  }, [user?.id])

  /**
   * Resume a monitor
   */
  const resumeMonitor = useCallback(async (monitorId) => {
    if (!user?.id) {
      throw new Error('User not authenticated')
    }

    setError(null)

    try {
      const updatedMonitor = await monitorService.resumeMonitor(monitorId)
      setMonitors(prev =>
        prev.map(m => (m.id === monitorId ? updatedMonitor : m))
      )
      return updatedMonitor
    } catch (err) {
      let errorMessage = err.message || 'Failed to resume monitor'
      if (err.response?.data?.message) {
        errorMessage = err.response.data.message
      }
      setError(errorMessage)
      throw new Error(errorMessage)
    }
  }, [user?.id])

  /**
   * Get a specific monitor by ID
   */
  const getMonitor = useCallback((monitorId) => {
    return monitors.find(m => m.id === monitorId) || null
  }, [monitors])

  /**
   * Check if a URL is a duplicate
   */
  const checkDuplicateUrl = useCallback((url, excludeMonitorId = null) => {
    const normalizedUrl = url.toLowerCase().trim()
    return monitors.some(m => {
      if (excludeMonitorId && m.id === excludeMonitorId) {
        return false
      }
      return m.url.toLowerCase() === normalizedUrl
    })
  }, [monitors])

  return {
    monitors,
    isLoading,
    error,
    addMonitor,
    updateMonitor,
    deleteMonitor,
    pauseMonitor,
    resumeMonitor,
    getMonitor,
    checkDuplicateUrl,
    totalCount: monitors.length,
  }
}
