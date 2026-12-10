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
      <div className="min-h-screen bg-primary-50 flex items-center justify-center">
        <Spinner size="lg" />
      </div>
    )
  }

  // Already authenticated (restored session or just logged in): go to dashboard.
  if (isAuthenticated) {
    return <Navigate to="/dashboard" replace />
  }

  return (
    <div className="min-h-screen bg-primary-50 flex items-center justify-center px-4 py-12 sm:px-6">
      <div className="w-full max-w-[440px]">
        <div className="text-center mb-8">
          <div className="flex justify-center mb-6">
            <Logo size="lg" />
          </div>
          <h1 className="text-2xl font-bold text-primary tracking-tight">
            Welcome back!
          </h1>
          <p className="mt-2 text-sm text-gray-600 leading-relaxed">
            Sign in to your UptimeWatch account to manage your website monitoring.
          </p>
        </div>

        <div className="bg-white rounded-2xl border border-gray-200 shadow-card p-6 sm:p-8">
          <form className="space-y-5" onSubmit={handleSubmit}>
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
                  className="font-medium text-accent hover:text-accent-600 transition-colors"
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

            <div className="text-center pt-2">
              <span className="text-sm text-gray-600">
                Don't have an account?{' '}
                <Link
                  to="/register"
                  className="font-medium text-accent hover:text-accent-600 transition-colors"
                >
                  Create one
                </Link>
              </span>
            </div>
          </form>
        </div>
      </div>
    </div>
  )
}

export default Login
