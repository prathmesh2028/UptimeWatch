import React, { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import { Link } from 'react-router-dom'
import profileService from '../services/profileService'
import Button from '../components/ui/Button'
import Input from '../components/ui/Input'
import PasswordInput from '../components/ui/PasswordInput'
import { ArrowLeft, User, Lock, Shield, Check, X, Eye, EyeOff } from 'lucide-react'

const ProfileSettings = () => {
  const { user, logout, updateUser } = useAuth()
  const { success, error: showError } = useToast()
  const navigate = useNavigate()

  const [profile, setProfile] = useState(null)
  const [isLoading, setIsLoading] = useState(true)

  // Personal Information state
  const [isEditingProfile, setIsEditingProfile] = useState(false)
  const [fullName, setFullName] = useState('')
  const [isUpdatingProfile, setIsUpdatingProfile] = useState(false)

  // Password change state
  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [isChangingPassword, setIsChangingPassword] = useState(false)
  const [showCurrentPassword, setShowCurrentPassword] = useState(false)
  const [showNewPassword, setShowNewPassword] = useState(false)
  const [showConfirmPassword, setShowConfirmPassword] = useState(false)

  // Email change state
  const [newEmail, setNewEmail] = useState('')
  const [emailCurrentPassword, setEmailCurrentPassword] = useState('')
  const [isRequestingEmailChange, setIsRequestingEmailChange] = useState(false)
  const [emailChangePending, setEmailChangePending] = useState(false)

  useEffect(() => {
    loadProfile()
  }, [])

  const loadProfile = async () => {
    try {
      const data = await profileService.getMyProfile()
      setProfile(data)
      setFullName(data.fullName)
    } catch (err) {
      showError('Failed to load profile information')
    } finally {
      setIsLoading(false)
    }
  }

  const handleUpdateProfile = async () => {
    if (!fullName.trim()) {
      showError('Full name is required')
      return
    }

    setIsUpdatingProfile(true)
    try {
      const updatedProfile = await profileService.updateMyProfile(fullName)
      updateUser({ ...user, fullName: updatedProfile.fullName })
      success('Profile updated successfully!')
      setIsEditingProfile(false)
      loadProfile()
    } catch (err) {
      showError(err.response?.data?.message || 'Failed to update profile')
    } finally {
      setIsUpdatingProfile(false)
    }
  }

  const handleCancelEditProfile = () => {
    setFullName(profile?.fullName || '')
    setIsEditingProfile(false)
  }

  const getPasswordStrength = (password) => {
    let strength = 0
    if (password.length >= 8) strength++
    if (/[A-Z]/.test(password)) strength++
    if (/[a-z]/.test(password)) strength++
    if (/[0-9]/.test(password)) strength++
    if (/[^A-Za-z0-9]/.test(password)) strength++
    return strength
  }

  const getPasswordStrengthLabel = (strength) => {
    if (strength <= 1) return { label: 'Weak', color: 'text-red-600', bg: 'bg-red-100' }
    if (strength <= 3) return { label: 'Fair', color: 'text-yellow-600', bg: 'bg-yellow-100' }
    return { label: 'Strong', color: 'text-green-600', bg: 'bg-green-100' }
  }

  const handleChangePassword = async () => {
    if (!currentPassword || !newPassword || !confirmPassword) {
      showError('All password fields are required')
      return
    }

    if (newPassword !== confirmPassword) {
      showError('New passwords do not match')
      return
    }

    if (newPassword === currentPassword) {
      showError('New password must be different from current password')
      return
    }

    const strength = getPasswordStrength(newPassword)
    if (strength < 3) {
      showError('Password is too weak. Please use a stronger password.')
      return
    }

    setIsChangingPassword(true)
    try {
      await profileService.changeMyPassword(currentPassword, newPassword)
      success('Password changed successfully. Please sign in again.')
      await logout()
      navigate('/login', { replace: true })
    } catch (err) {
      showError(err.response?.data?.message || 'Failed to change password')
    } finally {
      setIsChangingPassword(false)
    }
  }

  const handleRequestEmailChange = async () => {
    if (!newEmail.trim()) {
      showError('New email is required')
      return
    }

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
    if (!emailRegex.test(newEmail)) {
      showError('Invalid email format')
      return
    }

    if (!emailCurrentPassword) {
      showError('Current password is required')
      return
    }

    setIsRequestingEmailChange(true)
    try {
      await profileService.requestEmailChange(newEmail, emailCurrentPassword)
      success('Email change verification sent. Please check your new email address.')
      setEmailChangePending(true)
      setNewEmail('')
      setEmailCurrentPassword('')
    } catch (err) {
      showError(err.response?.data?.message || 'Failed to request email change')
    } finally {
      setIsRequestingEmailChange(false)
    }
  }

  const formatDate = (dateString) => {
    if (!dateString) return 'N/A'
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
    })
  }

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-gray-600">Loading profile...</div>
      </div>
    )
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="bg-white border-b border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center h-16">
            <Link
              to="/dashboard"
              className="inline-flex items-center gap-2 text-gray-600 hover:text-navy-900 transition-colors"
            >
              <ArrowLeft className="h-5 w-5" />
              <span className="font-medium">Back to Dashboard</span>
            </Link>
          </div>
        </div>
      </header>

      <main className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-8">
          <h1 className="text-2xl font-bold text-navy-900 tracking-tight">
            Account Settings
          </h1>
          <p className="mt-2 text-sm text-gray-500">
            Manage your personal information and account security.
          </p>
        </div>

        {/* Personal Information Section */}
        <div className="bg-white rounded-lg border border-gray-200 p-6 mb-6">
          <div className="flex items-center gap-3 mb-6">
            <div className="h-10 w-10 rounded-full bg-navy-100 flex items-center justify-center">
              <User className="h-5 w-5 text-navy-900" />
            </div>
            <h2 className="text-lg font-semibold text-navy-900">Personal Information</h2>
          </div>

          <div className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Full Name
              </label>
              {isEditingProfile ? (
                <Input
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                  placeholder="Enter your full name"
                  disabled={isUpdatingProfile}
                />
              ) : (
                <div className="p-3 bg-gray-50 rounded-lg border border-gray-200 text-gray-900">
                  {profile?.fullName || 'N/A'}
                </div>
              )}
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Email Address
              </label>
              <div className="p-3 bg-gray-50 rounded-lg border border-gray-200 text-gray-900">
                {profile?.email || 'N/A'}
              </div>
            </div>

            {isEditingProfile ? (
              <div className="flex gap-3 pt-2">
                <Button
                  onClick={handleUpdateProfile}
                  isLoading={isUpdatingProfile}
                  className="min-w-[100px]"
                >
                  Save Changes
                </Button>
                <Button
                  variant="ghost"
                  onClick={handleCancelEditProfile}
                  disabled={isUpdatingProfile}
                >
                  Cancel
                </Button>
              </div>
            ) : (
              <Button
                variant="outline"
                onClick={() => setIsEditingProfile(true)}
                className="mt-2"
              >
                Edit Profile
              </Button>
            )}
          </div>
        </div>

        {/* Change Password Section */}
        <div className="bg-white rounded-lg border border-gray-200 p-6 mb-6">
          <div className="flex items-center gap-3 mb-6">
            <div className="h-10 w-10 rounded-full bg-navy-100 flex items-center justify-center">
              <Lock className="h-5 w-5 text-navy-900" />
            </div>
            <h2 className="text-lg font-semibold text-navy-900">Change Password</h2>
          </div>

          <div className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Current Password
              </label>
              <div className="relative">
                <PasswordInput
                  value={currentPassword}
                  onChange={(e) => setCurrentPassword(e.target.value)}
                  placeholder="Enter current password"
                  disabled={isChangingPassword}
                />
              </div>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                New Password
              </label>
              <div className="relative">
                <PasswordInput
                  value={newPassword}
                  onChange={(e) => setNewPassword(e.target.value)}
                  placeholder="Enter new password"
                  disabled={isChangingPassword}
                />
              </div>
              {newPassword && (
                <div className="mt-2">
                  <div className="flex items-center gap-2 mb-2">
                    <div className="flex-1 h-2 bg-gray-200 rounded-full overflow-hidden">
                      <div
                        className={`h-full transition-all ${
                          getPasswordStrength(newPassword) <= 1
                            ? 'bg-red-500'
                            : getPasswordStrength(newPassword) <= 3
                            ? 'bg-yellow-500'
                            : 'bg-green-500'
                        }`}
                        style={{
                          width: `${(getPasswordStrength(newPassword) / 5) * 100}%`,
                        }}
                      />
                    </div>
                    <span
                      className={`text-xs font-medium ${
                        getPasswordStrengthLabel(getPasswordStrength(newPassword)).color
                      }`}
                    >
                      {getPasswordStrengthLabel(getPasswordStrength(newPassword)).label}
                    </span>
                  </div>
                  <div className="space-y-1">
                    <div className="flex items-center gap-2 text-xs text-gray-600">
                      {newPassword.length >= 8 ? (
                        <Check className="h-3 w-3 text-green-600" />
                      ) : (
                        <X className="h-3 w-3 text-gray-400" />
                      )}
                      <span>At least 8 characters</span>
                    </div>
                    <div className="flex items-center gap-2 text-xs text-gray-600">
                      {/[A-Z]/.test(newPassword) ? (
                        <Check className="h-3 w-3 text-green-600" />
                      ) : (
                        <X className="h-3 w-3 text-gray-400" />
                      )}
                      <span>One uppercase letter</span>
                    </div>
                    <div className="flex items-center gap-2 text-xs text-gray-600">
                      {/[a-z]/.test(newPassword) ? (
                        <Check className="h-3 w-3 text-green-600" />
                      ) : (
                        <X className="h-3 w-3 text-gray-400" />
                      )}
                      <span>One lowercase letter</span>
                    </div>
                    <div className="flex items-center gap-2 text-xs text-gray-600">
                      {/[0-9]/.test(newPassword) ? (
                        <Check className="h-3 w-3 text-green-600" />
                      ) : (
                        <X className="h-3 w-3 text-gray-400" />
                      )}
                      <span>One number</span>
                    </div>
                    <div className="flex items-center gap-2 text-xs text-gray-600">
                      {/[^A-Za-z0-9]/.test(newPassword) ? (
                        <Check className="h-3 w-3 text-green-600" />
                      ) : (
                        <X className="h-3 w-3 text-gray-400" />
                      )}
                      <span>One special character</span>
                    </div>
                  </div>
                </div>
              )}
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Confirm New Password
              </label>
              <PasswordInput
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                placeholder="Confirm new password"
                disabled={isChangingPassword}
              />
              {confirmPassword && newPassword !== confirmPassword && (
                <p className="mt-1 text-xs text-red-600">Passwords do not match</p>
              )}
            </div>

            <Button
              onClick={handleChangePassword}
              isLoading={isChangingPassword}
              className="mt-2"
            >
              Change Password
            </Button>
          </div>
        </div>

        {/* Email Change Section */}
        <div className="bg-white rounded-lg border border-gray-200 p-6 mb-6">
          <div className="flex items-center gap-3 mb-6">
            <div className="h-10 w-10 rounded-full bg-navy-100 flex items-center justify-center">
              <Shield className="h-5 w-5 text-navy-900" />
            </div>
            <h2 className="text-lg font-semibold text-navy-900">Change Email Address</h2>
          </div>

          {emailChangePending ? (
            <div className="p-4 bg-yellow-50 border border-yellow-200 rounded-lg">
              <p className="text-sm text-yellow-800">
                A verification email has been sent to your new email address. Please follow the
                instructions in the email to complete the change.
              </p>
            </div>
          ) : (
            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  New Email Address
                </label>
                <Input
                  type="email"
                  value={newEmail}
                  onChange={(e) => setNewEmail(e.target.value)}
                  placeholder="Enter new email address"
                  disabled={isRequestingEmailChange}
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Current Password
                </label>
                <PasswordInput
                  value={emailCurrentPassword}
                  onChange={(e) => setEmailCurrentPassword(e.target.value)}
                  placeholder="Enter current password to confirm"
                  disabled={isRequestingEmailChange}
                />
              </div>

              <Button
                onClick={handleRequestEmailChange}
                isLoading={isRequestingEmailChange}
                className="mt-2"
              >
                Request Email Change
              </Button>
            </div>
          )}
        </div>

        {/* Account Information Section */}
        <div className="bg-white rounded-lg border border-gray-200 p-6">
          <div className="flex items-center gap-3 mb-6">
            <div className="h-10 w-10 rounded-full bg-navy-100 flex items-center justify-center">
              <Shield className="h-5 w-5 text-navy-900" />
            </div>
            <h2 className="text-lg font-semibold text-navy-900">Account Information</h2>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Account ID
              </label>
              <div className="p-3 bg-gray-50 rounded-lg border border-gray-200 text-sm text-gray-900 font-mono">
                {profile?.id || 'N/A'}
              </div>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Account Status
              </label>
              <div className="p-3 bg-gray-50 rounded-lg border border-gray-200 text-sm text-gray-900">
                {profile?.accountStatus || 'N/A'}
              </div>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Registered Email
              </label>
              <div className="p-3 bg-gray-50 rounded-lg border border-gray-200 text-sm text-gray-900">
                {profile?.email || 'N/A'}
              </div>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Account Created
              </label>
              <div className="p-3 bg-gray-50 rounded-lg border border-gray-200 text-sm text-gray-900">
                {formatDate(profile?.createdAt)}
              </div>
            </div>
          </div>
        </div>
      </main>
    </div>
  )
}

export default ProfileSettings
