import React, { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useToast } from '../context/ToastContext'
import Logo from '../components/ui/Logo'
import Input from '../components/ui/Input'
import Button from '../components/ui/Button'
import { validateEmail } from '../utils/validation'
import authService from '../services/authService'
import { Mail, ArrowLeft, CheckCircle } from 'lucide-react'

const ForgotPassword = () => {
  const navigate = useNavigate()
  const { success, error: showError } = useToast()

  const [email, setEmail] = useState('')
  const [error, setError] = useState('')
  const [isLoading, setIsLoading] = useState(false)
  const [isSubmitted, setIsSubmitted] = useState(false)

  const validateForm = () => {
    if (!email.trim()) {
      setError('Email is required')
      return false
    }

    if (!validateEmail(email)) {
      setError('Please enter a valid email address')
      return false
    }

    setError('')
    return true
  }

  const handleSubmit = async (e) => {
    e.preventDefault()

    if (!validateForm()) {
      return
    }

    setIsLoading(true)

    try {
      await authService.forgotPassword(email)
      setIsSubmitted(true)
      success('Password reset link sent to your email')
    } catch (err) {
      showError('An error occurred. Please try again.')
    } finally {
      setIsLoading(false)
    }
  }

  const handleChange = (e) => {
    setEmail(e.target.value)
    if (error) {
      setError('')
    }
  }

  if (isSubmitted) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-navy-50 via-white to-electric-50 flex items-center justify-center px-4">
        <div className="max-w-md w-full">
          <div className="bg-white py-8 px-4 shadow-card rounded-xl sm:px-10 text-center">
            <div className="flex justify-center mb-6">
              <div className="p-4 bg-green-100 rounded-full">
                <CheckCircle className="h-12 w-12 text-green-600" />
              </div>
            </div>
            <h2 className="text-2xl font-bold text-navy-900 mb-2">
              Check your email
            </h2>
            <p className="text-gray-600 mb-6">
              We've sent a password reset link to{' '}
              <span className="font-medium text-navy-900">{email}</span>
            </p>
            <p className="text-sm text-gray-500 mb-6">
              The link will expire in 24 hours. If you don't receive it, check your spam folder.
            </p>
            <Button
              variant="secondary"
              onClick={() => {
                setIsSubmitted(false)
                setEmail('')
              }}
              className="w-full"
            >
              Resend email
            </Button>
            <div className="mt-4">
              <Link
                to="/login"
                className="inline-flex items-center text-sm text-electric-600 hover:text-electric-500 transition-colors"
              >
                <ArrowLeft className="h-4 w-4 mr-1" />
                Back to login
              </Link>
            </div>
          </div>
        </div>
      </div>
    )
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-navy-50 via-white to-electric-50 flex items-center justify-center px-4">
      <div className="max-w-md w-full">
        <div className="sm:mx-auto sm:w-full mb-8">
          <div className="flex justify-center mb-6">
            <Logo size="lg" />
          </div>
          <h2 className="text-center text-3xl font-bold text-navy-900">
            Reset your password
          </h2>
          <p className="mt-2 text-center text-sm text-gray-600">
            Enter your email and we'll send you a reset link
          </p>
        </div>

        <div className="bg-white py-8 px-4 shadow-card rounded-xl sm:px-10">
          <form className="space-y-6" onSubmit={handleSubmit}>
            <div className="flex justify-center mb-4">
              <div className="p-3 bg-navy-100 rounded-full">
                <Mail className="h-8 w-8 text-navy-600" />
              </div>
            </div>

            <Input
              label="Email address"
              type="email"
              id="email"
              name="email"
              value={email}
              onChange={handleChange}
              error={error}
              placeholder="you@example.com"
              required
              autoComplete="email"
            />

            <Button
              type="submit"
              variant="primary"
              size="lg"
              isLoading={isLoading}
              className="w-full"
            >
              Send reset link
            </Button>

            <div className="text-center">
              <Link
                to="/login"
                className="inline-flex items-center text-sm text-electric-600 hover:text-electric-500 transition-colors"
              >
                <ArrowLeft className="h-4 w-4 mr-1" />
                Back to login
              </Link>
            </div>
          </form>
        </div>
      </div>
    </div>
  )
}

export default ForgotPassword
