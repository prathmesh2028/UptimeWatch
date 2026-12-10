import React from 'react'
import { Plus } from 'lucide-react'
import Button from '../ui/Button'
import MonitorCard from './MonitorCard'

const MonitorList = ({ monitors, onAddMonitor, onEditMonitor, onDeleteMonitor, onViewMonitor, onPauseMonitor, onResumeMonitor }) => {
  if (monitors.length === 0) {
    return null
  }

  return (
    <div className="bg-white rounded-xl border border-gray-200 shadow-card overflow-hidden">
      <div className="px-6 py-5 border-b border-gray-100 flex items-center justify-between">
        <div>
          <h2 className="text-base font-semibold text-navy-900">Your Monitors</h2>
          <p className="mt-1 text-sm text-gray-500">
            Keep track of all your websites from a single dashboard.
          </p>
        </div>
        <Button
          variant="primary"
          size="sm"
          onClick={onAddMonitor}
        >
          <Plus className="h-4 w-4 mr-1.5" />
          Add Monitor
        </Button>
      </div>

      <div className="p-5">
        <div className="grid gap-4">
          {monitors.map((monitor) => (
            <MonitorCard
              key={monitor.id}
              monitor={monitor}
              onEdit={onEditMonitor}
              onDelete={onDeleteMonitor}
              onView={onViewMonitor}
              onPause={onPauseMonitor}
              onResume={onResumeMonitor}
            />
          ))}
        </div>
      </div>
    </div>
  )
}

export default MonitorList
