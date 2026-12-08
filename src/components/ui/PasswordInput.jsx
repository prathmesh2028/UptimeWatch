import React, { useState } from 'react'
import { Eye, EyeOff } from 'lucide-react'

const PasswordInput = ({
  label,
  error,
  helperText,
  id,
  className = '',
  required = false,
  showStrength = false,
  strength = 0,
  ...props
}) => {
  const [showPassword, setShowPassword] = useState(false)
  const inputId = id || `password-${Math.random().toString(36).substr(2, 9)}`

  const getStrengthColor = (strength) => {
    if (strength === 0) return 'bg-red-500'
    if (strength === 1) return 'bg-orange-500'
    if (strength === 2) return 'bg-yellow-500'
    if (strength === 3) return 'bg-green-400'
    return 'bg-green-500'
  }

  const getStrengthLabel = (strength) => {
    if (strength === 0) return 'Weak'
    if (strength === 1) return 'Fair'
    if (strength === 2) return 'Good'
    if (strength === 3) return 'Strong'
    return 'Very Strong'
  }

  return (
    <div className="w-full">
      {label && (
        <label
          htmlFor={inputId}
          className="block text-sm font-medium text-gray-700 mb-1.5"
        >
          {label}
          {required && <span className="text-red-500 ml-1">*</span>}
        </label>
      )}
      <div className="relative">
        <input
          id={inputId}
          type={showPassword ? 'text' : 'password'}
          className={`
            w-full px-3.5 py-2.5 pr-10 rounded-lg border
            ${error ? 'border-red-300 focus:border-red-500 focus:ring-red-500' : 'border-gray-300 focus:border-navy-500 focus:ring-navy-500'}
            focus:outline-none focus:ring-2 focus:ring-offset-0
            shadow-input transition-colors duration-200
            text-sm
            ${className}
          `}
          {...props}
        />
        <button
          type="button"
          onClick={() => setShowPassword(!showPassword)}
          className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600 transition-colors"
          tabIndex={-1}
        >
          {showPassword ? (
            <EyeOff className="h-4 w-4" />
          ) : (
            <Eye className="h-4 w-4" />
          )}
        </button>
      </div>
      {showStrength && (
        <div className="mt-2">
          <div className="flex items-center justify-between mb-1">
            <div className="h-1.5 flex-1 bg-gray-200 rounded-full overflow-hidden">
              <div
                className={`h-full ${getStrengthColor(strength)} transition-all duration-300`}
                style={{ width: `${(strength / 4) * 100}%` }}
              />
            </div>
            <span className="ml-2 text-xs text-gray-600">
              {getStrengthLabel(strength)}
            </span>
          </div>
        </div>
      )}
      {error && (
        <p className="mt-1.5 text-sm text-red-600">{error}</p>
      )}
      {helperText && !error && (
        <p className="mt-1.5 text-sm text-gray-500">{helperText}</p>
      )}
    </div>
  )
}

export default PasswordInput
