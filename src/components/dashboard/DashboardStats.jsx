import React from 'react'
import StatCard from './StatCard'
import { Monitor, Percent, Timer, AlertTriangle } from 'lucide-react'

const DashboardStats = ({ summary }) => {
  const formatUptime = (value) => {
    if (value === null || value === undefined) return '—'
    return `${value.toFixed(1)}%`
  }

  const formatResponseTime = (value) => {
    if (value === null || value === undefined) return '—'
    return `${Math.round(value)}ms`
  }

  const stats = [
    {
      key: 'totalMonitors',
      title: 'Total Monitors',
      value: summary.totalMonitors.toString(),
      icon: Monitor,
    },
    {
      key: 'overallUptime',
      title: 'Overall Uptime',
      value: formatUptime(summary.overallUptimePercentage),
      icon: Percent,
      hint: summary.overallUptimePercentage !== null ? `Last ${summary.uptimePeriod}` : 'Awaiting monitoring data',
    },
    {
      key: 'avgResponseTime',
      title: 'Average Response Time',
      value: formatResponseTime(summary.averageResponseTimeMs),
      icon: Timer,
      hint: summary.averageResponseTimeMs !== null ? `Last ${summary.responseTimePeriod}` : 'Available after monitoring starts',
    },
    {
      key: 'activeIncidents',
      title: 'Active Incidents',
      value: summary.activeIncidents.toString(),
      icon: AlertTriangle,
      hint: summary.activeIncidents > 0 ? 'Open incidents' : 'No active incidents',
    },
  ]

  return (
    <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-5">
      {stats.map((stat) => (
        <StatCard
          key={stat.key}
          title={stat.title}
          value={stat.value}
          icon={stat.icon}
          hint={stat.hint}
        />
      ))}
    </div>
  )
}

export default DashboardStats
