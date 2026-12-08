import React, { useState } from 'react'
import { X } from 'lucide-react'
import Button from '../ui/Button'
import Input from '../ui/Input'
import { validateMonitorName, validateMonitorUrl, normalizeUrl } from '../../utils/validation'

const AddMonitorModal = ({ isOpen, onClose, onAdd, isAdding = false, existingUrls = [] }) => {
  const [name, setName] = useState('')
  const [url, setUrl] = useState('')
  const [errors, setErrors] = useState({})

  // Reset form when modal opens/closes
  React.useEffect(() => {
    if (isOpen) {
      setName('')
      setUrl('')
      setErrors({})
    }
  }, [isOpen])

  const validateForm = () => {
    const newErrors = {}

    const nameValidation = validateMonitorName(name)
    if (!nameValidation.isValid) {
      newErrors.name = nameValidation.error
    }

    const urlValidation = validateMonitorUrl(url)
    if (!urlValidation.isValid) {
      newErrors.url = urlValidation.error
    }

    // Check for duplicate URL
    if (!newErrors.url) {
      const normalizedUrl = normalizeUrl(url).toLowerCase()
      if (existingUrls.some(existingUrl => existingUrl.toLowerCase() === normalizedUrl)) {
        newErrors.url = 'A monitor with this URL already exists'
      }
    }

    setErrors(newErrors)
    return Object.keys(newErrors).length === 0
  }

  const handleSubmit = (e) => {
    e.preventDefault()

    if (!validateForm()) {
      return
    }

    const normalizedUrl = normalizeUrl(url)
    onAdd({
      name: name.trim(),
      url: normalizedUrl,
    })
  }

  if (!isOpen) return null

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
      {/* Backdrop */}
      <div
        className="fixed inset-0 bg-black/50 transition-opacity"
        onClick={onClose}
        aria-hidden="true"
      />

      {/* Modal */}
      <div className="relative bg-white rounded-xl shadow-lg w-full max-w-md">
        {/* Header */}
        <div className="flex items-center justify-between px-6 py-4 border-b border-gray-200">
          <h2 className="text-lg font-semibold text-navy-900">Add Monitor</h2>
          <button
            type="button"
            onClick={onClose}
            className="p-1 rounded-lg hover:bg-gray-100 transition-colors"
            disabled={isAdding}
          >
            <X className="h-5 w-5 text-gray-500" />
          </button>
        </div>

        {/* Form */}
        <form onSubmit={handleSubmit} className="px-6 py-4 space-y-4">
          <Input
            id="monitor-name"
            label="Monitor Name"
            placeholder="e.g., My Portfolio"
            value={name}
            onChange={(e) => setName(e.target.value)}
            error={errors.name}
            required
            disabled={isAdding}
            maxLength={100}
          />

          <Input
            id="monitor-url"
            label="Website URL"
            placeholder="e.g., https://myportfolio.com"
            value={url}
            onChange={(e) => setUrl(e.target.value)}
            error={errors.url}
            helperText="Enter the full URL of your website"
            required
            disabled={isAdding}
            maxLength={500}
          />

          {/* Footer */}
          <div className="flex items-center justify-end gap-3 pt-4">
            <Button
              type="button"
              variant="secondary"
              onClick={onClose}
              disabled={isAdding}
            >
              Cancel
            </Button>
            <Button
              type="submit"
              variant="primary"
              isLoading={isAdding}
            >
              Add Monitor
            </Button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default AddMonitorModal
