import React from 'react'
import { History } from 'lucide-react'

const RecentActivity = () => {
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
          Website monitoring activity will appear here once monitoring
          functionality is implemented.
        </p>
      </div>
    </div>
  )
}

export default RecentActivity
