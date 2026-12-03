import React, { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import DashboardHeader from '../components/dashboard/DashboardHeader'
import StatCard from '../components/dashboard/StatCard'
import MonitorEmptyState from '../components/dashboard/MonitorEmptyState'
import RecentActivity from '../components/dashboard/RecentActivity'
import { Monitor, Percent, Timer, AlertTriangle } from 'lucide-react'

// Static placeholder values for this phase.
// Replace with real data from Spring Boot APIs when monitoring is implemented.
const stats = [
  { key: 'totalMonitors', title: 'Total Monitors', value: '0', icon: Monitor },
  { key: 'overallUptime', title: 'Overall Uptime', value: '—', icon: Percent },
  { key: 'avgResponseTime', title: 'Average Response Time', value: '—', icon: Timer },
  { key: 'activeIncidents', title: 'Active Incidents', value: '0', icon: AlertTriangle },
]

const Dashboard = () => {
  const { user, logout } = useAuth()
  const { success, error: showError } = useToast()
  const navigate = useNavigate()
  const [isLoggingOut, setIsLoggingOut] = useState(false)

  const handleLogout = async () => {
    setIsLoggingOut(true)
    try {
      await logout()
      success('Logged out successfully!', 3000)
      navigate('/login', { replace: true })
    } catch (err) {
      showError('Logout failed. Please try again.')
    } finally {
      setIsLoggingOut(false)
    }
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <DashboardHeader user={user} onLogout={handleLogout} isLoggingOut={isLoggingOut} />

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-8">
          <div className="flex flex-wrap items-center gap-3">
            <h1 className="text-2xl font-bold text-navy-900 tracking-tight">
              Welcome back, {user?.fullName || 'User'}!
            </h1>
            <span className="inline-flex items-center gap-1.5 rounded-full border border-gray-200 bg-white px-3 py-1 text-xs font-medium text-gray-600">
              <span className="h-1.5 w-1.5 rounded-full bg-electric-500" />
              Monitoring workspace
            </span>
          </div>
          <p className="mt-2 text-sm text-gray-500">
            Monitor your websites and keep track of their availability from one place.
          </p>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4 mb-8">
          {stats.map((stat) => (
            <StatCard
              key={stat.key}
              title={stat.title}
              value={stat.value}
              icon={stat.icon}
            />
          ))}
        </div>

        <div className="grid grid-cols-1 xl:grid-cols-3 gap-6">
          <div className="xl:col-span-2">
            <MonitorEmptyState />
          </div>
          <RecentActivity />
        </div>
      </main>
    </div>
  )
}

export default Dashboard
