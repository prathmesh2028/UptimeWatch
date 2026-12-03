import React from 'react'
import { Navigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import Spinner from '../ui/Spinner'
import Button from '../ui/Button'

// Frontend navigation control only.
// This is NOT actual authorization. Real authorization must be enforced
// by the Spring Boot backend via Spring Security.
const ProtectedRoute = ({ children }) => {
  const { isAuthenticated, isLoading, authError, checkAuth } = useAuth()

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-navy-50 via-white to-electric-50 flex items-center justify-center">
        <Spinner size="lg" />
      </div>
    )
  }

  // The auth check could not complete (backend unreachable, server error).
  // This is not a logout — offer a retry instead of redirecting.
  if (authError && !isAuthenticated) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-navy-50 via-white to-electric-50 flex items-center justify-center px-4">
        <div className="bg-white py-8 px-6 shadow-card rounded-xl max-w-md w-full text-center">
          <h2 className="text-xl font-bold text-navy-900">Connection problem</h2>
          <p className="mt-2 text-sm text-gray-600">{authError}</p>
          <Button
            variant="primary"
            className="mt-6"
            onClick={() => checkAuth()}
          >
            Try again
          </Button>
        </div>
      </div>
    )
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />
  }

  return children
}

export default ProtectedRoute
