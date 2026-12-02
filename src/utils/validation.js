// Client-side validation utilities only.
// These are for UI feedback and user experience.
// Actual validation must be performed by the Spring Boot backend.

export const validateEmail = (email) => {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  return emailRegex.test(email)
}

// Client-side password validation for UI feedback only.
// The Spring Boot backend must perform actual password validation and hashing.
export const validatePassword = (password) => {
  const errors = []

  if (password.length < 8) {
    errors.push('Password must be at least 8 characters long')
  }

  if (!/[A-Z]/.test(password)) {
    errors.push('Password must contain at least one uppercase letter')
  }

  if (!/[a-z]/.test(password)) {
    errors.push('Password must contain at least one lowercase letter')
  }

  if (!/[0-9]/.test(password)) {
    errors.push('Password must contain at least one number')
  }

  if (!/[^A-Za-z0-9]/.test(password)) {
    errors.push('Password must contain at least one special character')
  }

  return {
    isValid: errors.length === 0,
    errors,
  }
}

export const calculatePasswordStrength = (password) => {
  let strength = 0

  if (password.length >= 8) strength += 20
  if (password.length >= 12) strength += 10
  if (/[A-Z]/.test(password)) strength += 15
  if (/[a-z]/.test(password)) strength += 15
  if (/[0-9]/.test(password)) strength += 15
  if (/[^A-Za-z0-9]/.test(password)) strength += 15
  if (password.length >= 16) strength += 10

  return Math.min(strength, 100)
}

export const validateFullName = (name) => {
  return name.trim().length >= 2
}
