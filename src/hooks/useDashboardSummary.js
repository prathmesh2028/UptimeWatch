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
    upMonitors: 0,
    downMonitors: 0,
    pendingMonitors: 0,
    pausedMonitors: 0,
    overallUptimePercentage: null,
    averageResponseTimeMs: null,
    activeIncidents: 0,
    uptimePeriod: '30d',
    responseTimePeriod: '24h',
  })
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    if (!user?.id) {
      setSummary({
        totalMonitors: 0,
        upMonitors: 0,
        downMonitors: 0,
        pendingMonitors: 0,
        pausedMonitors: 0,
        overallUptimePercentage: null,
        averageResponseTimeMs: null,
        activeIncidents: 0,
        uptimePeriod: '30d',
        responseTimePeriod: '24h',
      })
      setIsLoading(false)
      setError(null)
      return
    }

    setIsLoading(true)
    setError(null)

    const fetchSummary = async () => {
      try {
        const data = await dashboardService.getSummary()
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
