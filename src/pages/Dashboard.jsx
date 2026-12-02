import React from 'react'
import { useAuth } from '../context/AuthContext'
import Logo from '../components/ui/Logo'
import Button from '../components/ui/Button'
import { Activity, Clock, BarChart3, Plus } from 'lucide-react'

const Dashboard = () => {
  const { user, logout } = useAuth()

  const handleLogout = async () => {
    await logout()
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <nav className="bg-white border-b border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between h-16">
            <div className="flex items-center">
              <Logo size="md" />
            </div>
            <div className="flex items-center gap-4">
              <span className="text-sm text-gray-700">Welcome, {user?.fullName || 'User'}</span>
              <Button variant="ghost" size="sm" onClick={handleLogout}>
                Sign out
              </Button>
            </div>
          </div>
        </div>
      </nav>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-8">
          <h1 className="text-2xl font-bold text-navy-900">Dashboard</h1>
          <p className="text-gray-600 mt-1">Monitor your websites and track uptime</p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
          <div className="bg-white p-6 rounded-xl shadow-card">
            <div className="flex items-center gap-3 mb-4">
              <div className="p-2 bg-green-100 rounded-lg">
                <Activity className="h-5 w-5 text-green-600" />
              </div>
              <span className="text-sm font-medium text-gray-600">Monitors</span>
            </div>
            <div className="text-3xl font-bold text-navy-900">0</div>
          </div>

          <div className="bg-white p-6 rounded-xl shadow-card">
            <div className="flex items-center gap-3 mb-4">
              <div className="p-2 bg-electric-100 rounded-lg">
                <Clock className="h-5 w-5 text-electric-600" />
              </div>
              <span className="text-sm font-medium text-gray-600">Avg Response</span>
            </div>
            <div className="text-3xl font-bold text-navy-900">-</div>
          </div>

          <div className="bg-white p-6 rounded-xl shadow-card">
            <div className="flex items-center gap-3 mb-4">
              <div className="p-2 bg-navy-100 rounded-lg">
                <BarChart3 className="h-5 w-5 text-navy-600" />
              </div>
              <span className="text-sm font-medium text-gray-600">Overall Uptime</span>
            </div>
            <div className="text-3xl font-bold text-navy-900">-</div>
          </div>
        </div>

        <div className="bg-white rounded-xl shadow-card p-8">
          <div className="text-center py-12">
            <div className="flex justify-center mb-4">
              <div className="p-4 bg-navy-100 rounded-full">
                <Plus className="h-8 w-8 text-navy-600" />
              </div>
            </div>
            <h3 className="text-lg font-medium text-navy-900 mb-2">
              No monitors yet
            </h3>
            <p className="text-gray-600 mb-6">
              Add your first website to start monitoring its uptime
            </p>
            <Button variant="primary" size="lg">
              Add your first monitor
            </Button>
          </div>
        </div>
      </main>
    </div>
  )
}

export default Dashboard
