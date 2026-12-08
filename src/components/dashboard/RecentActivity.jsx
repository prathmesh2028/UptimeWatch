import React from 'react'
import { History, Plus, Trash2, Edit2 } from 'lucide-react'
import { getRelativeTime } from '../../utils/dateUtils'

const RecentActivity = ({ activities = [], isLoading = false }) => {
  const getActivityIcon = (type) => {
    switch (type) {
      case 'MONITOR_ADDED':
        return <Plus className="h-4 w-4 text-green-600" />
      case 'MONITOR_DELETED':
        return <Trash2 className="h-4 w-4 text-red-600" />
      case 'MONITOR_UPDATED':
        return <Edit2 className="h-4 w-4 text-electric-600" />
      default:
        return <History className="h-4 w-4 text-gray-500" />
    }
  }

  const getActivityIconBg = (type) => {
    switch (type) {
      case 'MONITOR_ADDED':
        return 'bg-green-50'
      case 'MONITOR_DELETED':
        return 'bg-red-50'
      case 'MONITOR_UPDATED':
        return 'bg-electric-50'
      default:
        return 'bg-gray-50'
    }
  }

  if (isLoading) {
    return (
      <div className="bg-white rounded-xl border border-gray-200 shadow-card">
        <div className="px-6 py-5 border-b border-gray-100">
          <h2 className="text-base font-semibold text-navy-900">Recent Activity</h2>
        </div>
        <div className="px-6 py-10 text-center">
          <div className="inline-block h-5 w-5 animate-spin rounded-full border-2 border-gray-300 border-t-navy-600" />
        </div>
      </div>
    )
  }

  if (activities.length === 0) {
    return (
      <div className="bg-white rounded-xl border border-gray-200 shadow-card">
        <div className="px-6 py-5 border-b border-gray-100">
          <h2 className="text-base font-semibold text-navy-900">Recent Activity</h2>
        </div>

        <div className="px-6 py-10 text-center">
          <div className="mx-auto mb-4 flex h-11 w-11 items-center justify-center rounded-full bg-navy-50">
            <History className="h-5 w-5 text-navy-500" />
          </div>
          <h3 className="text-sm font-semibold text-navy-900">No recent activity</h3>
          <p className="mx-auto mt-1.5 max-w-sm text-sm text-gray-500">
            Your monitor activities will appear here.
          </p>
        </div>
      </div>
    )
  }

  return (
    <div className="bg-white rounded-xl border border-gray-200 shadow-card">
      <div className="px-6 py-5 border-b border-gray-100">
        <h2 className="text-base font-semibold text-navy-900">Recent Activity</h2>
      </div>

      <div className="px-6 py-4">
        <div className="space-y-4">
          {activities.map((activity) => (
            <div key={activity.id} className="flex items-start gap-3">
              <div className={`flex h-8 w-8 flex-shrink-0 items-center justify-center rounded-full ${getActivityIconBg(activity.type)}`}>
                {getActivityIcon(activity.type)}
              </div>
              <div className="flex-1 min-w-0">
                <p className="text-sm text-navy-900">{activity.message}</p>
                <p className="mt-0.5 text-xs text-gray-500">{getRelativeTime(activity.createdAt)}</p>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}

export default RecentActivity
