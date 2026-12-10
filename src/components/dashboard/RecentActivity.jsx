import React, { useState } from 'react'
import { History, Plus, Trash2, Edit2 } from 'lucide-react'
import { getRelativeTime } from '../../utils/dateUtils'

const RecentActivity = ({ activities = [], isLoading = false, onClearActivity }) => {
  const [isClearDialogOpen, setIsClearDialogOpen] = useState(false)
  const [isClearing, setIsClearing] = useState(false)

  const handleClearActivity = async () => {
    if (!onClearActivity) return

    setIsClearing(true)
    try {
      await onClearActivity()
      setIsClearDialogOpen(false)
    } catch (err) {
      console.error('Failed to clear activity:', err)
    } finally {
      setIsClearing(false)
    }
  }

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
      <div className="bg-white rounded-xl border border-gray-200 shadow-card overflow-hidden">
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
      <div className="bg-white rounded-xl border border-gray-200 shadow-card overflow-hidden">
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
    <div className="bg-white rounded-xl border border-gray-200 shadow-card overflow-hidden">
      <div className="px-6 py-5 border-b border-gray-100 flex items-center justify-between">
        <h2 className="text-base font-semibold text-navy-900">Recent Activity</h2>
        {onClearActivity && activities.length > 0 && (
          <button
            onClick={() => setIsClearDialogOpen(true)}
            className="flex items-center gap-1.5 text-sm text-gray-500 hover:text-red-600 transition-colors"
            disabled={isClearing}
          >
            <Trash2 className="h-4 w-4" />
            <span>Clear</span>
          </button>
        )}
      </div>

      <div className="px-6 py-5">
        <div className="space-y-5">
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

      {/* Confirmation Dialog */}
      {isClearDialogOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50">
          <div className="bg-white rounded-xl shadow-lg max-w-md w-full mx-4 p-6">
            <h3 className="text-lg font-semibold text-navy-900 mb-2">Clear all recent activity?</h3>
            <p className="text-sm text-gray-600 mb-6">
              Are you sure you want to permanently delete your entire activity history? This action cannot be undone.
            </p>
            <div className="flex justify-end gap-3">
              <button
                onClick={() => setIsClearDialogOpen(false)}
                disabled={isClearing}
                className="px-4 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-lg hover:bg-gray-50 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
              >
                Cancel
              </button>
              <button
                onClick={handleClearActivity}
                disabled={isClearing}
                className="px-4 py-2 text-sm font-medium text-white bg-red-600 rounded-lg hover:bg-red-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed flex items-center gap-2"
              >
                {isClearing ? (
                  <>
                    <div className="h-4 w-4 animate-spin rounded-full border-2 border-white border-t-transparent" />
                    <span>Clearing...</span>
                  </>
                ) : (
                  'Clear All Activity'
                )}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

export default RecentActivity
