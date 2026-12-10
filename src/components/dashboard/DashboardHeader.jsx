import React, { useState, useRef, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { LayoutDashboard, LogOut, User, Settings, ChevronDown } from 'lucide-react'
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
  const [isDropdownOpen, setIsDropdownOpen] = useState(false)
  const dropdownRef = useRef(null)

  useEffect(() => {
    const handleClickOutside = (event) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
        setIsDropdownOpen(false)
      }
    }

    document.addEventListener('mousedown', handleClickOutside)
    return () => {
      document.removeEventListener('mousedown', handleClickOutside)
    }
  }, [])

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

            <div className="flex items-center gap-2" ref={dropdownRef}>
              <button
                onClick={() => setIsDropdownOpen(!isDropdownOpen)}
                className="h-9 w-9 rounded-full bg-navy-900 text-white flex items-center justify-center text-sm font-semibold hover:bg-navy-800 transition-colors relative"
              >
                {getInitials(user)}
                <ChevronDown className="h-3 w-3 absolute -bottom-0.5 -right-0.5 bg-navy-900 rounded-full p-0.5" />
              </button>

              {isDropdownOpen && (
                <div className="absolute right-0 top-12 w-56 bg-white rounded-lg shadow-lg border border-gray-200 py-1 z-50">
                  <div className="px-4 py-2 border-b border-gray-100">
                    <p className="text-sm font-medium text-navy-900">{user?.fullName || 'User'}</p>
                    <p className="text-xs text-gray-500 truncate">{user?.email}</p>
                  </div>
                  <Link
                    to="/settings/profile"
                    className="flex items-center gap-2 px-4 py-2 text-sm text-gray-700 hover:bg-gray-50 transition-colors"
                    onClick={() => setIsDropdownOpen(false)}
                  >
                    <Settings className="h-4 w-4" />
                    Account Settings
                  </Link>
                  <button
                    onClick={() => {
                      onLogout()
                      setIsDropdownOpen(false)
                    }}
                    disabled={isLoggingOut}
                    className="w-full flex items-center gap-2 px-4 py-2 text-sm text-red-600 hover:bg-red-50 transition-colors text-left"
                  >
                    <LogOut className="h-4 w-4" />
                    Log out
                  </button>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </header>
  )
}

export default DashboardHeader
