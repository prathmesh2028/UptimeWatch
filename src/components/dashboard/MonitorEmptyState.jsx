import React from 'react'
import { Radar, Plus } from 'lucide-react'
import Button from '../ui/Button'

const MonitorEmptyState = () => {
  return (
    <div className="bg-white rounded-xl border border-gray-200 shadow-card">
      <div className="px-6 py-5 border-b border-gray-100">
        <h2 className="text-base font-semibold text-navy-900">Your Monitors</h2>
        <p className="mt-1 text-sm text-gray-500">
          Keep track of all your websites from a single dashboard.
        </p>
      </div>

      <div className="px-6 py-14 text-center">
        <div className="mx-auto mb-5 flex h-14 w-14 items-center justify-center rounded-2xl bg-navy-50">
          <Radar className="h-7 w-7 text-navy-600" />
        </div>
        <h3 className="text-lg font-semibold text-navy-900">No monitors yet</h3>
        <p className="mx-auto mt-2 max-w-md text-sm text-gray-500">
          You haven't added any websites to monitor. Start monitoring your first
          website in a future update.
        </p>
        <div className="mt-6 inline-flex flex-col items-center gap-2">
          <Button variant="primary" size="md" disabled>
            <Plus className="h-4 w-4 mr-1.5" />
            Add Your First Monitor
          </Button>
          <span className="inline-flex items-center rounded-full bg-navy-50 px-2.5 py-0.5 text-xs font-medium text-navy-600">
            Coming Soon
          </span>
        </div>
      </div>
    </div>
  )
}

export default MonitorEmptyState
