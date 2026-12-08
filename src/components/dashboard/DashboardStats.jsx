import React from 'react'
import StatCard from './StatCard'
import { Monitor, Percent, Timer, AlertTriangle } from 'lucide-react'

const DashboardStats = ({ totalMonitors = 0 }) => {
  const stats = [
    {
      key: 'totalMonitors',
      title: 'Total Monitors',
      value: totalMonitors.toString(),
      icon: Monitor,
    },
    {
      key: 'overallUptime',
      title: 'Overall Uptime',
      value: '—',
      icon: Percent,
      hint: 'Awaiting monitoring data',
    },
    {
      key: 'avgResponseTime',
      title: 'Average Response Time',
      value: '—',
      icon: Timer,
      hint: 'Available after monitoring starts',
    },
    {
      key: 'activeIncidents',
      title: 'Active Incidents',
      value: '—',
      icon: AlertTriangle,
      hint: 'Incident tracking not enabled',
    },
  ]

  return (
    <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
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
