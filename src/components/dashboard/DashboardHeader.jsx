import React from 'react'
import { Link } from 'react-router-dom'
import { LayoutDashboard, LogOut } from 'lucide-react'
import Logo from '../ui/Logo'
import Button from '../ui/Button'

const getInitials = (user) => {
  const name = user?.fullName?.trim()
  if (name) {
    const parts = name.split(/\s+/)
    return (parts[0][0] + (parts.length > 1 ? parts[parts.length - 1][0] : '')).toUpperCase()
  }
  return (user?.email?.[0] || 'U').toUpperCase()
}

const DashboardHeader = ({ user, onLogout, isLoggingOut = false }) => {
  return (
    <header className="bg-white border-b border-gray-200 sticky top-0 z-40">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between items-center h-16">
          <div className="flex items-center gap-8">
            <Link to="/dashboard" aria-label="UptimeWatch home">
              <Logo size="md" />
            </Link>

            <nav className="hidden sm:flex items-center gap-1">
              <Link
                to="/dashboard"
                className="inline-flex items-center gap-2 px-3 py-2 rounded-lg text-sm font-medium bg-navy-50 text-navy-900"
              >
                <LayoutDashboard className="h-4 w-4" />
                Dashboard
              </Link>
            </nav>
          </div>

          <div className="flex items-center gap-3">
            <div className="hidden md:flex flex-col items-end mr-1">
              <span className="text-sm font-medium text-navy-900 leading-tight">
                {user?.fullName || 'User'}
              </span>
              <span className="text-xs text-gray-500 leading-tight truncate max-w-[200px]">
                {user?.email}
              </span>
            </div>

            <div className="flex items-center gap-2">
              <div className="h-9 w-9 rounded-full bg-navy-900 text-white flex items-center justify-center text-sm font-semibold">
                {getInitials(user)}
              </div>
              <Button
                variant="ghost"
                size="sm"
                onClick={onLogout}
                isLoading={isLoggingOut}
                className="text-gray-600 hover:text-navy-900"
              >
                <LogOut className="h-4 w-4 mr-1.5" />
                <span className="hidden sm:inline">Log out</span>
              </Button>
            </div>
          </div>
        </div>
      </div>
    </header>
  )
}

export default DashboardHeader
