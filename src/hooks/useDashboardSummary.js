import { useState, useEffect } from 'react'
import { useAuth } from '../context/AuthContext'
import dashboardService from '../services/dashboardService'

/**
 * Custom hook for fetching dashboard summary
 */
export const useDashboardSummary = () => {
  const { user } = useAuth()
  const [summary, setSummary] = useState({
    totalMonitors: 0,
    overallUptimePercentage: null,
    averageResponseTimeMs: null,
    activeIncidents: null,
  })
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    if (!user?.id) {
      setSummary({
        totalMonitors: 0,
        overallUptimePercentage: null,
        averageResponseTimeMs: null,
        activeIncidents: null,
      })
      setIsLoading(false)
      setError(null)
      return
    }

    setIsLoading(true)
    setError(null)

    const fetchSummary = async () => {
      try {
        const data = await dashboardService.getDashboardSummary()
        setSummary(data)
      } catch (err) {
        console.error('Error loading dashboard summary:', err)
        setError('Failed to load dashboard summary')
      } finally {
        setIsLoading(false)
      }
    }

    fetchSummary()
  }, [user?.id])

  return {
    summary,
    isLoading,
    error,
  }
}
