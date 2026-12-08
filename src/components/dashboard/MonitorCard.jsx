import React, { useState } from 'react'
import { MoreVertical, ExternalLink, Clock, Pause, Play } from 'lucide-react'
import Button from '../ui/Button'
import { formatDate, getRelativeTime } from '../../utils/dateUtils'

const MonitorCard = ({ monitor, onEdit, onDelete, onView, onPause, onResume }) => {
  const [showMenu, setShowMenu] = useState(false)

  const getStatusBadge = (status) => {
    const styles = {
      NOT_CHECKED: 'bg-gray-100 text-gray-600',
      UP: 'bg-green-100 text-green-700',
      DOWN: 'bg-red-100 text-red-700',
      PENDING: 'bg-yellow-100 text-yellow-700',
      PAUSED: 'bg-gray-100 text-gray-600',
    }

    const labels = {
      NOT_CHECKED: 'Not Checked',
      UP: 'Online',
      DOWN: 'Offline',
      PENDING: 'Pending',
      PAUSED: 'Paused',
    }

    return (
      <span className={`inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 text-xs font-medium ${styles[status] || styles.NOT_CHECKED}`}>
        {(status === 'PENDING' || status === 'PAUSED') && <Clock className="h-3 w-3" />}
        {labels[status] || 'Unknown'}
      </span>
    )
  }

  const handleEdit = () => {
    setShowMenu(false)
    onEdit(monitor)
  }

  const handleDelete = () => {
    setShowMenu(false)
    onDelete(monitor)
  }

  const handleView = () => {
    onView(monitor)
  }

  const handlePause = () => {
    setShowMenu(false)
    onPause(monitor)
  }

  const handleResume = () => {
    setShowMenu(false)
    onResume(monitor)
  }

  const formatResponseTime = (ms) => {
    if (ms === null || ms === undefined) return '—'
    return `${ms}ms`
  }

  return (
    <div className="bg-white rounded-lg border border-gray-200 hover:border-gray-300 transition-colors">
      <div className="p-4">
        <div className="flex items-start justify-between gap-4">
          <div className="flex-1 min-w-0">
            <div className="flex items-center gap-2 mb-1">
              <h3 className="text-sm font-semibold text-navy-900 truncate">
                {monitor.name}
              </h3>
              {getStatusBadge(monitor.status)}
            </div>
            <a
              href={monitor.url}
              target="_blank"
              rel="noopener noreferrer"
              className="flex items-center gap-1 text-xs text-gray-500 hover:text-electric-600 transition-colors truncate"
              onClick={(e) => e.stopPropagation()}
            >
              <ExternalLink className="h-3 w-3 flex-shrink-0" />
              <span className="truncate">{monitor.url}</span>
            </a>
            <div className="mt-2 flex items-center gap-4 text-xs text-gray-400">
              <span>Last check: {monitor.lastCheckedAt ? getRelativeTime(monitor.lastCheckedAt) : 'Never'}</span>
              <span>Response: {formatResponseTime(monitor.lastResponseTimeMs)}</span>
            </div>
          </div>

          {/* Action Menu */}
          <div className="relative">
            <Button
              variant="ghost"
              size="sm"
              onClick={() => setShowMenu(!showMenu)}
              className="p-1.5 text-gray-400 hover:text-navy-600"
            >
              <MoreVertical className="h-4 w-4" />
            </Button>

            {showMenu && (
              <>
                <div
                  className="fixed inset-0 z-10"
                  onClick={() => setShowMenu(false)}
                />
                <div className="absolute right-0 top-full mt-1 w-40 bg-white rounded-lg border border-gray-200 shadow-lg py-1 z-20">
                  <button
                    type="button"
                    onClick={handleView}
                    className="w-full px-3 py-2 text-left text-sm text-gray-700 hover:bg-gray-50 transition-colors"
                  >
                    View Details
                  </button>
                  <button
                    type="button"
                    onClick={handleEdit}
                    className="w-full px-3 py-2 text-left text-sm text-gray-700 hover:bg-gray-50 transition-colors"
                  >
                    Edit
                  </button>
                  {monitor.enabled ? (
                    <button
                      type="button"
                      onClick={handlePause}
                      className="w-full px-3 py-2 text-left text-sm text-gray-700 hover:bg-gray-50 transition-colors flex items-center gap-2"
                    >
                      <Pause className="h-3 w-3" />
                      Pause
                    </button>
                  ) : (
                    <button
                      type="button"
                      onClick={handleResume}
                      className="w-full px-3 py-2 text-left text-sm text-gray-700 hover:bg-gray-50 transition-colors flex items-center gap-2"
                    >
                      <Play className="h-3 w-3" />
                      Resume
                    </button>
                  )}
                  <hr className="my-1 border-gray-100" />
                  <button
                    type="button"
                    onClick={handleDelete}
                    className="w-full px-3 py-2 text-left text-sm text-red-600 hover:bg-red-50 transition-colors"
                  >
                    Delete
                  </button>
                </div>
              </>
            )}
          </div>
        </div>
      </div>
    </div>
  )
}

export default MonitorCard
