import React, { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import Logo from '../components/ui/Logo'
import Input from '../components/ui/Input'
import PasswordInput from '../components/ui/PasswordInput'
import Button from '../components/ui/Button'
import Checkbox from '../components/ui/Checkbox'
import Spinner from '../components/ui/Spinner'
import { Activity, BarChart3, Clock, Shield } from 'lucide-react'

const Login = () => {
  const { login, isAuthenticated, isLoading: authLoading, isWakingUp } = useAuth()
  const { error: showError, success } = useToast()
  const navigate = useNavigate()

  const [formData, setFormData] = useState({
    email: '',
    password: '',
    rememberMe: false,
  })

  const [errors, setErrors] = useState({})
  const [isLoading, setIsLoading] = useState(false)

  const validateForm = () => {
    const newErrors = {}

    if (!formData.email.trim()) {
      newErrors.email = 'Email is required'
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.email)) {
      newErrors.email = 'Please enter a valid email address'
    }

    if (!formData.password) {
      newErrors.password = 'Password is required'
    }

    setErrors(newErrors)
    return Object.keys(newErrors).length === 0
  }

  const handleSubmit = async (e) => {
    e.preventDefault()

    if (!validateForm()) {
      return
    }

    setIsLoading(true)

    try {
      await login(formData.email, formData.password, formData.rememberMe)
      success('Logged in successfully!', 3000)
      navigate('/dashboard', { replace: true })
    } catch (err) {
      if (err.response?.status === 401) {
        showError('Invalid email or password')
      } else if (err.response?.status === 429) {
        showError('Too many login attempts. Please try again later.')
      } else {
        // Handle wake-up service errors
        if (err.message && err.message.includes('wake-up')) {
          showError(err.message)
        } else {
          showError('An error occurred. Please try again.')
        }
      }
    } finally {
      setIsLoading(false)
    }
  }

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target
    setFormData((prev) => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value,
    }))

    if (errors[name]) {
      setErrors((prev) => ({
        ...prev,
        [name]: '',
      }))
    }
  }

  // Wait for the auth restoration check before deciding where to send the user.
  if (authLoading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-navy-50 via-white to-electric-50 flex items-center justify-center">
        <Spinner size="lg" />
      </div>
    )
  }

  // Already authenticated (restored session or just logged in): go to dashboard.
  if (isAuthenticated) {
    return <Navigate to="/dashboard" replace />
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-navy-50 via-white to-electric-50 flex">
      <div className="flex-1 flex flex-col justify-center py-12 px-4 sm:px-6 lg:px-8">
        <div className="sm:mx-auto sm:w-full sm:max-w-md">
          <div className="flex justify-center mb-8">
            <Logo size="lg" />
          </div>

          <h2 className="text-center text-3xl font-bold text-navy-900">
            Welcome back
          </h2>
          <p className="mt-2 text-center text-sm text-gray-600">
            Sign in to your UptimeWatch account to monitor your websites
          </p>
        </div>

        <div className="mt-8 sm:mx-auto sm:w-full sm:max-w-md">
          <div className="bg-white py-8 px-4 shadow-card rounded-xl sm:px-10">
            <form className="space-y-6" onSubmit={handleSubmit}>
              <Input
                label="Email address"
                type="email"
                id="email"
                name="email"
                value={formData.email}
                onChange={handleChange}
                error={errors.email}
                placeholder="you@example.com"
                required
                autoComplete="email"
              />

              <PasswordInput
                label="Password"
                id="password"
                name="password"
                value={formData.password}
                onChange={handleChange}
                error={errors.password}
                placeholder="••••••••"
                required
                autoComplete="current-password"
              />

              <div className="flex items-center justify-between">
                <Checkbox
                  id="remember-me"
                  name="rememberMe"
                  label="Remember me"
                  checked={formData.rememberMe}
                  onChange={handleChange}
                />

                <div className="text-sm">
                  <Link
                    to="/forgot-password"
                    className="font-medium text-electric-600 hover:text-electric-500 transition-colors"
                  >
                    Forgot password?
                  </Link>
                </div>
              </div>

              <Button
                type="submit"
                variant="primary"
                size="lg"
                isLoading={isLoading || isWakingUp}
                className="w-full"
              >
                {isLoading || isWakingUp ? 'Signing in...' : 'Sign in'}
              </Button>

              <div className="text-center">
                <span className="text-sm text-gray-600">
                  Don't have an account?{' '}
                  <Link
                    to="/register"
                    className="font-medium text-electric-600 hover:text-electric-500 transition-colors"
                  >
                    Create one
                  </Link>
                </span>
              </div>
            </form>
          </div>
        </div>
      </div>

      <div className="hidden lg:flex lg:w-1/2 bg-navy-900 items-center justify-center p-12">
        <div className="max-w-lg">
          <div className="space-y-8">
            <div className="flex items-center gap-4 text-white">
              <div className="p-3 bg-navy-800 rounded-lg">
                <Activity className="h-6 w-6 text-electric-400" />
              </div>
              <div>
                <h3 className="font-semibold text-lg">Real-time Monitoring</h3>
                <p className="text-navy-300 text-sm">
                  Monitor your websites 24/7 with instant alerts
                </p>
              </div>
            </div>

            <div className="flex items-center gap-4 text-white">
              <div className="p-3 bg-navy-800 rounded-lg">
                <BarChart3 className="h-6 w-6 text-electric-400" />
              </div>
              <div>
                <h3 className="font-semibold text-lg">Detailed Analytics</h3>
                <p className="text-navy-300 text-sm">
                  Track uptime, response times, and performance metrics
                </p>
              </div>
            </div>

            <div className="flex items-center gap-4 text-white">
              <div className="p-3 bg-navy-800 rounded-lg">
                <Clock className="h-6 w-6 text-electric-400" />
              </div>
              <div>
                <h3 className="font-semibold text-lg">Uptime History</h3>
                <p className="text-navy-300 text-sm">
                  View historical data and downtime incidents
                </p>
              </div>
            </div>

            <div className="flex items-center gap-4 text-white">
              <div className="p-3 bg-navy-800 rounded-lg">
                <Shield className="h-6 w-6 text-electric-400" />
              </div>
              <div>
                <h3 className="font-semibold text-lg">Email Notifications</h3>
                <p className="text-navy-300 text-sm">
                  Get instant alerts when your website goes down
                </p>
              </div>
            </div>
          </div>

          <div className="mt-12 p-6 bg-navy-800 rounded-xl">
            <div className="flex items-center gap-3 mb-4">
              <div className="h-2 w-2 bg-green-400 rounded-full animate-pulse" />
              <span className="text-green-400 font-medium text-sm">Live Monitoring</span>
            </div>
            <div className="space-y-3">
              <div className="flex items-center justify-between text-white">
                <span className="text-sm">example.com</span>
                <span className="text-xs px-2 py-1 bg-green-500/20 text-green-400 rounded-full">
                  Online
                </span>
              </div>
              <div className="flex items-center justify-between text-white">
                <span className="text-sm">mysite.io</span>
                <span className="text-xs px-2 py-1 bg-green-500/20 text-green-400 rounded-full">
                  Online
                </span>
              </div>
              <div className="flex items-center justify-between text-white">
                <span className="text-sm">app.dev</span>
                <span className="text-xs px-2 py-1 bg-green-500/20 text-green-400 rounded-full">
                  Online
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default Login
