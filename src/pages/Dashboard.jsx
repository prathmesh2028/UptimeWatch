import React, { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import { useMonitors } from '../hooks/useMonitors'
import { useRecentActivity } from '../hooks/useRecentActivity'
import { useDashboardSummary } from '../hooks/useDashboardSummary'
import DashboardHeader from '../components/dashboard/DashboardHeader'
import DashboardStats from '../components/dashboard/DashboardStats'
import MonitorEmptyState from '../components/dashboard/MonitorEmptyState'
import MonitorList from '../components/dashboard/MonitorList'
import RecentActivity from '../components/dashboard/RecentActivity'
import AddMonitorModal from '../components/dashboard/AddMonitorModal'
import EditMonitorModal from '../components/dashboard/EditMonitorModal'
import DeleteMonitorDialog from '../components/dashboard/DeleteMonitorDialog'
import MonitorDetailsDialog from '../components/dashboard/MonitorDetailsDialog'

const Dashboard = () => {
  const { user, logout } = useAuth()
  const { success, error: showError } = useToast()
  const navigate = useNavigate()
  const [isLoggingOut, setIsLoggingOut] = useState(false)

  // Monitor management
  const {
    monitors,
    isLoading: monitorsLoading,
    error: monitorsError,
    addMonitor,
    updateMonitor,
    deleteMonitor,
    totalCount,
  } = useMonitors()

  // Activity tracking
  const {
    activities,
    isLoading: activityLoading,
    addMonitorActivity,
    deleteMonitorActivity,
    updateMonitorActivity,
    refreshAfterMonitoring,
    clearActivity,
  } = useRecentActivity()

  // Dashboard summary
  const { summary } = useDashboardSummary()

  // Modal states
  const [isAddModalOpen, setIsAddModalOpen] = useState(false)
  const [isEditModalOpen, setIsEditModalOpen] = useState(false)
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = useState(false)
  const [isDetailsDialogOpen, setIsDetailsDialogOpen] = useState(false)
  const [selectedMonitor, setSelectedMonitor] = useState(null)

  // Loading states
  const [isAdding, setIsAdding] = useState(false)
  const [isUpdating, setIsUpdating] = useState(false)
  const [isDeleting, setIsDeleting] = useState(false)

  const handleLogout = async () => {
    setIsLoggingOut(true)
    try {
      await logout()
      success('Logged out successfully!', 3000)
      navigate('/login', { replace: true })
    } catch (err) {
      showError('Logout failed. Please try again.')
    } finally {
      setIsLoggingOut(false)
    }
  }

  const handleAddMonitor = async (monitorData) => {
    setIsAdding(true)
    try {
      const newMonitor = await addMonitor(monitorData)
      if (newMonitor) {
        await addMonitorActivity(newMonitor.name, newMonitor.id)
        success('Monitor added successfully!')
        setIsAddModalOpen(false)
      }
    } catch (err) {
      showError(err.message || 'Failed to add monitor')
    } finally {
      setIsAdding(false)
    }
  }

  const handleEditMonitor = (monitor) => {
    setSelectedMonitor(monitor)
    setIsEditModalOpen(true)
  }

  const handleUpdateMonitor = async (updates) => {
    if (!selectedMonitor) return

    setIsUpdating(true)
    try {
      const updatedMonitor = await updateMonitor(selectedMonitor.id, updates)
      if (updatedMonitor) {
        await updateMonitorActivity(updatedMonitor.name, updatedMonitor.id)
        success('Monitor updated successfully!')
        setIsEditModalOpen(false)
        setSelectedMonitor(null)
      }
    } catch (err) {
      showError(err.message || 'Failed to update monitor')
    } finally {
      setIsUpdating(false)
    }
  }

  const handleDeleteMonitor = (monitor) => {
    setSelectedMonitor(monitor)
    setIsDeleteDialogOpen(true)
  }

  const handleConfirmDelete = async () => {
    if (!selectedMonitor) return

    setIsDeleting(true)
    try {
      await deleteMonitor(selectedMonitor.id)
      await deleteMonitorActivity(selectedMonitor.name, selectedMonitor.id)
      success('Monitor deleted successfully!')
      setIsDeleteDialogOpen(false)
      setSelectedMonitor(null)
    } catch (err) {
      showError(err.message || 'Failed to delete monitor')
    } finally {
      setIsDeleting(false)
    }
  }

  const handleViewMonitor = (monitor) => {
    setSelectedMonitor(monitor)
    setIsDetailsDialogOpen(true)
  }

  const handlePauseMonitor = async (monitor) => {
    try {
      await monitors.pauseMonitor(monitor.id)
      success('Monitor paused successfully!')
    } catch (err) {
      showError(err.message || 'Failed to pause monitor')
    }
  }

  const handleResumeMonitor = async (monitor) => {
    try {
      await monitors.resumeMonitor(monitor.id)
      success('Monitor resumed successfully!')
    } catch (err) {
      showError(err.message || 'Failed to resume monitor')
    }
  }

  const getExistingUrls = () => {
    return monitors.map(m => m.url)
  }

  const handleClearActivity = async () => {
    try {
      await clearActivity()
      success('Recent activity cleared successfully!')
    } catch (err) {
      showError(err.message || 'Failed to clear activity')
    }
  }

  // Check if user has a valid ID
  if (!user?.id) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <p className="text-gray-600">Unable to load user information. Please try logging in again.</p>
        </div>
      </div>
    )
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <DashboardHeader user={user} onLogout={handleLogout} isLoggingOut={isLoggingOut} />

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-8">
          <div className="flex flex-wrap items-center gap-3">
            <h1 className="text-2xl font-bold text-navy-900 tracking-tight">
              Welcome back, {user?.fullName || 'User'}!
            </h1>
            <span className="inline-flex items-center gap-1.5 rounded-full border border-gray-200 bg-white px-3 py-1 text-xs font-medium text-gray-600">
              <span className="h-1.5 w-1.5 rounded-full bg-electric-500" />
              Monitoring workspace
            </span>
          </div>
          <p className="mt-2 text-sm text-gray-500">
            Monitor your websites and keep track of their availability from one place.
          </p>
        </div>

        <DashboardStats summary={summary} />

        <div className="mt-8 grid grid-cols-1 xl:grid-cols-3 gap-6">
          <div className="xl:col-span-2">
            {monitors.length === 0 ? (
              <MonitorEmptyState onAddMonitor={() => setIsAddModalOpen(true)} />
            ) : (
              <MonitorList
                monitors={monitors}
                onAddMonitor={() => setIsAddModalOpen(true)}
                onEditMonitor={handleEditMonitor}
                onDeleteMonitor={handleDeleteMonitor}
                onViewMonitor={handleViewMonitor}
                onPauseMonitor={handlePauseMonitor}
                onResumeMonitor={handleResumeMonitor}
              />
            )}
          </div>
          <RecentActivity activities={activities} isLoading={activityLoading} onClearActivity={handleClearActivity} />
        </div>
      </main>

      {/* Modals */}
      <AddMonitorModal
        isOpen={isAddModalOpen}
        onClose={() => setIsAddModalOpen(false)}
        onAdd={handleAddMonitor}
        isAdding={isAdding}
        existingUrls={getExistingUrls()}
      />

      <EditMonitorModal
        isOpen={isEditModalOpen}
        onClose={() => {
          setIsEditModalOpen(false)
          setSelectedMonitor(null)
        }}
        onUpdate={handleUpdateMonitor}
        monitor={selectedMonitor}
        isUpdating={isUpdating}
        existingUrls={getExistingUrls()}
      />

      <DeleteMonitorDialog
        isOpen={isDeleteDialogOpen}
        onClose={() => {
          setIsDeleteDialogOpen(false)
          setSelectedMonitor(null)
        }}
        onConfirm={handleConfirmDelete}
        monitorName={selectedMonitor?.name || ''}
        isDeleting={isDeleting}
      />

      <MonitorDetailsDialog
        isOpen={isDetailsDialogOpen}
        onClose={() => {
          setIsDetailsDialogOpen(false)
          setSelectedMonitor(null)
        }}
        monitor={selectedMonitor}
      />
    </div>
  )
}

export default Dashboard
