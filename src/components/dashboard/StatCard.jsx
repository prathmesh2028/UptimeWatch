import React from 'react'

const StatCard = ({ title, value, icon: Icon, hint, className = '' }) => {
  return (
    <div className={`bg-white rounded-xl border border-gray-200 shadow-card hover:shadow-card-hover transition-shadow duration-200 p-6 ${className}`}>
      <div className="flex items-center justify-between">
        <span className="text-sm font-medium text-gray-500">{title}</span>
        {Icon && (
          <div className="p-2 rounded-lg bg-navy-50 text-navy-600">
            <Icon className="h-4 w-4" />
          </div>
        )}
      </div>
      <div className="mt-3 text-2xl font-bold text-navy-900 tracking-tight">{value}</div>
      {hint && <div className="mt-1 text-xs text-gray-400">{hint}</div>}
    </div>
  )
}

export default StatCard
