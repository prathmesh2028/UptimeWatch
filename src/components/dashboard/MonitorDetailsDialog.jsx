import React from 'react'
import { X, ExternalLink, Calendar, Clock, Globe } from 'lucide-react'
import Button from '../ui/Button'
import { formatDate, formatDateTime } from '../../utils/dateUtils'

const MonitorDetailsDialog = ({ isOpen, onClose, monitor = null }) => {
  if (!isOpen || !monitor) return null

  const getStatusBadge = (status) => {
    const styles = {
      NOT_CHECKED: 'bg-gray-100 text-gray-600',
      UP: 'bg-green-100 text-green-700',
      DOWN: 'bg-red-100 text-red-700',
      PENDING: 'bg-yellow-100 text-yellow-700',
    }

    const labels = {
      NOT_CHECKED: 'Not Checked',
      UP: 'Online',
      DOWN: 'Offline',
      PENDING: 'Pending',
    }

    return (
      <span className={`inline-flex items-center gap-1.5 rounded-full px-3 py-1 text-sm font-medium ${styles[status] || styles.NOT_CHECKED}`}>
        {status === 'PENDING' && <Clock className="h-4 w-4" />}
        {labels[status] || 'Unknown'}
      </span>
    )
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
      {/* Backdrop */}
      <div
        className="fixed inset-0 bg-black/50 transition-opacity"
        onClick={onClose}
        aria-hidden="true"
      />

      {/* Dialog */}
      <div className="relative bg-white rounded-xl shadow-lg w-full max-w-lg">
        {/* Header */}
        <div className="flex items-center justify-between px-6 py-4 border-b border-gray-200">
          <h2 className="text-lg font-semibold text-navy-900">Monitor Details</h2>
          <button
            type="button"
            onClick={onClose}
            className="p-1 rounded-lg hover:bg-gray-100 transition-colors"
          >
            <X className="h-5 w-5 text-gray-500" />
          </button>
        </div>

        {/* Content */}
        <div className="px-6 py-5 space-y-5">
          {/* Name and Status */}
          <div>
            <h3 className="text-xl font-semibold text-navy-900">{monitor.name}</h3>
            <div className="mt-2">{getStatusBadge(monitor.status)}</div>
          </div>

          {/* URL */}
          <div>
            <label className="block text-sm font-medium text-gray-500 mb-1.5">Website URL</label>
            <a
              href={monitor.url}
              target="_blank"
              rel="noopener noreferrer"
              className="flex items-center gap-2 text-sm text-navy-900 hover:text-electric-600 transition-colors break-all"
            >
              <ExternalLink className="h-4 w-4 flex-shrink-0" />
              <span>{monitor.url}</span>
            </a>
          </div>

          {/* Dates */}
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-500 mb-1.5 flex items-center gap-1.5">
                <Calendar className="h-4 w-4" />
                Added
              </label>
              <p className="text-sm text-navy-900">{formatDate(monitor.createdAt)}</p>
              <p className="text-xs text-gray-500 mt-0.5">{formatDateTime(monitor.createdAt)}</p>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-500 mb-1.5 flex items-center gap-1.5">
                <Clock className="h-4 w-4" />
                Last Updated
              </label>
              <p className="text-sm text-navy-900">{formatDate(monitor.updatedAt)}</p>
              <p className="text-xs text-gray-500 mt-0.5">{formatDateTime(monitor.updatedAt)}</p>
            </div>
          </div>

          {/* Monitor ID */}
          <div>
            <label className="block text-sm font-medium text-gray-500 mb-1.5 flex items-center gap-1.5">
              <Globe className="h-4 w-4" />
              Monitor ID
            </label>
            <p className="text-sm text-gray-600 font-mono">{monitor.id}</p>
          </div>
        </div>

        {/* Footer */}
        <div className="flex items-center justify-end px-6 py-4 bg-gray-50 rounded-b-xl">
          <Button variant="secondary" onClick={onClose}>
            Close
          </Button>
        </div>
      </div>
    </div>
  )
}

export default MonitorDetailsDialog
