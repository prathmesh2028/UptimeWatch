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
      <div className="min-h-screen bg-primary-50 flex items-center justify-center px-4 py-12 sm:px-6">
        <div className="w-full max-w-[440px]">
          <div className="bg-white rounded-2xl border border-gray-200 shadow-card p-6 sm:p-8 text-center">
            <div className="flex justify-center mb-6">
              <div className="p-4 bg-success-50 rounded-full">
                <CheckCircle className="h-12 w-12 text-success" />
              </div>
            </div>
            <h2 className="text-2xl font-bold text-primary mb-2">
              Check your email
            </h2>
            <p className="text-gray-600 mb-4">
              We've sent a password reset link to{' '}
              <span className="font-medium text-primary">{email}</span>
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
                className="inline-flex items-center text-sm text-accent hover:text-accent-600 transition-colors"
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
    <div className="min-h-screen bg-primary-50 flex items-center justify-center px-4 py-12 sm:px-6">
      <div className="w-full max-w-[440px]">
        <div className="text-center mb-8">
          <div className="flex justify-center mb-6">
            <Logo size="lg" />
          </div>
          <h1 className="text-2xl font-bold text-primary tracking-tight">
            Forgot password?
          </h1>
          <p className="mt-2 text-sm text-gray-600 leading-relaxed">
            Enter your email and we'll send you a reset link.
          </p>
        </div>

        <div className="bg-white rounded-2xl border border-gray-200 shadow-card p-6 sm:p-8">
          <form className="space-y-5" onSubmit={handleSubmit}>
            <div className="flex justify-center mb-2">
              <div className="p-3 bg-primary-100 rounded-full">
                <Mail className="h-8 w-8 text-primary" />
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

            <div className="text-center pt-2">
              <Link
                to="/login"
                className="inline-flex items-center text-sm text-accent hover:text-accent-600 transition-colors"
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
