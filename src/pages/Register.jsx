import React, { useState, useEffect } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import Logo from '../components/ui/Logo'
import Input from '../components/ui/Input'
import PasswordInput from '../components/ui/PasswordInput'
import Button from '../components/ui/Button'
import Checkbox from '../components/ui/Checkbox'
import Spinner from '../components/ui/Spinner'
import { validateEmail, validatePassword, calculatePasswordStrength, validateFullName } from '../utils/validation'

const Register = () => {
  const { register, isAuthenticated, isLoading: authLoading, isWakingUp } = useAuth()
  const { success, error: showError } = useToast()
  const navigate = useNavigate()

  const [formData, setFormData] = useState({
    fullName: '',
    email: '',
    password: '',
    confirmPassword: '',
    acceptTerms: false,
  })

  const [errors, setErrors] = useState({})
  const [isLoading, setIsLoading] = useState(false)
  const [passwordStrength, setPasswordStrength] = useState(0)

  useEffect(() => {
    setPasswordStrength(calculatePasswordStrength(formData.password))
  }, [formData.password])

  const validateForm = () => {
    const newErrors = {}

    if (!formData.fullName.trim()) {
      newErrors.fullName = 'Full name is required'
    } else if (!validateFullName(formData.fullName)) {
      newErrors.fullName = 'Name must be at least 2 characters'
    }

    if (!formData.email.trim()) {
      newErrors.email = 'Email is required'
    } else if (!validateEmail(formData.email)) {
      newErrors.email = 'Please enter a valid email address'
    }

    if (!formData.password) {
      newErrors.password = 'Password is required'
    } else {
      const passwordValidation = validatePassword(formData.password)
      if (!passwordValidation.isValid) {
        newErrors.password = passwordValidation.errors[0]
      }
    }

    if (!formData.confirmPassword) {
      newErrors.confirmPassword = 'Please confirm your password'
    } else if (formData.password !== formData.confirmPassword) {
      newErrors.confirmPassword = 'Passwords do not match'
    }

    if (!formData.acceptTerms) {
      newErrors.acceptTerms = 'You must accept the terms and conditions'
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
      await register(formData.fullName, formData.email, formData.password)
      success('Account created successfully!', 3000)
      navigate('/dashboard', { replace: true })
    } catch (err) {
      if (err.response?.status === 409) {
        showError('An account with this email already exists')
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

  // Already authenticated (restored session or just registered): go to dashboard.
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
            Create your account
          </h2>
          <p className="mt-2 text-center text-sm text-gray-600">
            Start monitoring your websites with UptimeWatch
          </p>
        </div>

        <div className="mt-8 sm:mx-auto sm:w-full sm:max-w-md">
          <div className="bg-white py-8 px-4 shadow-card rounded-xl sm:px-10">
            <form className="space-y-5" onSubmit={handleSubmit}>
              <Input
                label="Full name"
                type="text"
                id="fullName"
                name="fullName"
                value={formData.fullName}
                onChange={handleChange}
                error={errors.fullName}
                placeholder="John Doe"
                required
                autoComplete="name"
              />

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
                showStrength
                strength={passwordStrength}
                required
                autoComplete="new-password"
                helperText="Must be at least 8 characters with uppercase, lowercase, number, and special character"
              />

              <PasswordInput
                label="Confirm password"
                id="confirmPassword"
                name="confirmPassword"
                value={formData.confirmPassword}
                onChange={handleChange}
                error={errors.confirmPassword}
                placeholder="••••••••"
                required
                autoComplete="new-password"
              />

              <Checkbox
                id="accept-terms"
                name="acceptTerms"
                label={
                  <span>
                    I accept the{' '}
                    <Link
                      to="/terms"
                      className="text-electric-600 hover:text-electric-500 transition-colors"
                    >
                      Terms and Conditions
                    </Link>{' '}
                    and{' '}
                    <Link
                      to="/privacy"
                      className="text-electric-600 hover:text-electric-500 transition-colors"
                    >
                      Privacy Policy
                    </Link>
                  </span>
                }
                checked={formData.acceptTerms}
                onChange={handleChange}
                error={errors.acceptTerms}
              />

              <Button
                type="submit"
                variant="primary"
                size="lg"
                isLoading={isLoading || isWakingUp}
                className="w-full"
              >
                {isLoading || isWakingUp ? 'Registering user...' : 'Create account'}
              </Button>

              <div className="text-center">
                <span className="text-sm text-gray-600">
                  Already have an account?{' '}
                  <Link
                    to="/login"
                    className="font-medium text-electric-600 hover:text-electric-500 transition-colors"
                  >
                    Sign in
                  </Link>
                </span>
              </div>
            </form>
          </div>
        </div>
      </div>

      <div className="hidden lg:flex lg:w-1/2 bg-navy-900 items-center justify-center p-12">
        <div className="max-w-lg">
          <h2 className="text-3xl font-bold text-white mb-6">
            Why choose UptimeWatch?
          </h2>
          <div className="space-y-6">
            <div className="text-white">
              <h3 className="font-semibold text-lg mb-2">Instant Alerts</h3>
              <p className="text-navy-300 text-sm">
                Get notified immediately when your website goes down via email
              </p>
            </div>

            <div className="text-white">
              <h3 className="font-semibold text-lg mb-2">99.9% Uptime Monitoring</h3>
              <p className="text-navy-300 text-sm">
                Our global monitoring network checks your websites every minute
              </p>
            </div>

            <div className="text-white">
              <h3 className="font-semibold text-lg mb-2">Detailed Reports</h3>
              <p className="text-navy-300 text-sm">
                Access comprehensive uptime statistics and performance metrics
              </p>
            </div>

            <div className="text-white">
              <h3 className="font-semibold text-lg mb-2">Easy Integration</h3>
              <p className="text-navy-300 text-sm">
                Set up monitoring in seconds with our intuitive dashboard
              </p>
            </div>
          </div>

          <div className="mt-12 p-6 bg-navy-800 rounded-xl">
            <div className="grid grid-cols-3 gap-4 text-center">
              <div>
                <div className="text-3xl font-bold text-electric-400">99.9%</div>
                <div className="text-navy-300 text-sm mt-1">Uptime</div>
              </div>
              <div>
                <div className="text-3xl font-bold text-electric-400">1min</div>
                <div className="text-navy-300 text-sm mt-1">Check Interval</div>
              </div>
              <div>
                <div className="text-3xl font-bold text-electric-400">24/7</div>
                <div className="text-navy-300 text-sm mt-1">Monitoring</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default Register
