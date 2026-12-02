import React from 'react'
import { Activity } from 'lucide-react'

const Logo = ({ size = 'md', withText = true, className = '' }) => {
  const sizes = {
    sm: 'h-6 w-6',
    md: 'h-8 w-8',
    lg: 'h-10 w-10',
  }

  const textSizes = {
    sm: 'text-lg',
    md: 'text-xl',
    lg: 'text-2xl',
  }

  return (
    <div className={`flex items-center gap-2 ${className}`}>
      <div className="relative">
        <Activity className={`${sizes[size]} text-navy-900`} strokeWidth={2.5} />
        <div className="absolute inset-0 bg-electric-500 opacity-20 rounded-full blur-sm" />
      </div>
      {withText && (
        <span className={`${textSizes[size]} font-bold text-navy-900 tracking-tight`}>
          UptimeWatch
        </span>
      )}
    </div>
  )
}

export default Logo
