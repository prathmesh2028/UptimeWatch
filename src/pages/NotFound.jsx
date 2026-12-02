import React from 'react'
import { Link } from 'react-router-dom'
import Logo from '../components/ui/Logo'
import Button from '../components/ui/Button'
import { Home } from 'lucide-react'

const NotFound = () => {
  return (
    <div className="min-h-screen bg-gradient-to-br from-navy-50 via-white to-electric-50 flex items-center justify-center px-4">
      <div className="max-w-md w-full text-center">
        <div className="flex justify-center mb-8">
          <Logo size="lg" />
        </div>
        <h1 className="text-6xl font-bold text-navy-900 mb-4">404</h1>
        <h2 className="text-2xl font-semibold text-navy-900 mb-2">
          Page not found
        </h2>
        <p className="text-gray-600 mb-8">
          The page you're looking for doesn't exist or has been moved.
        </p>
        <Link to="/">
          <Button variant="primary" size="lg">
            <Home className="h-4 w-4 mr-2" />
            Go to home
          </Button>
        </Link>
      </div>
    </div>
  )
}

export default NotFound
