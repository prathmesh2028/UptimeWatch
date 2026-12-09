import React, { useState, useEffect } from 'react'

/**
 * RelativeTime Component
 * Displays a relative time (e.g., "5 minutes ago") that updates automatically.
 * Shows the exact timestamp on hover using the user's browser timezone.
 *
 * @param {string} timestamp - ISO-8601 timestamp string (e.g., "2026-12-09T07:42:35Z")
 * @param {string} fallback - Text to display when timestamp is null or invalid (default: "Never")
 */
const RelativeTime = ({ timestamp, fallback = 'Never' }) => {
  const [relativeTime, setRelativeTime] = useState(fallback)
  const [exactTime, setExactTime] = useState('')

  useEffect(() => {
    if (!timestamp) {
      setRelativeTime(fallback)
      setExactTime('')
      return
    }

    const date = new Date(timestamp)
    if (isNaN(date.getTime())) {
      setRelativeTime(fallback)
      setExactTime('')
      return
    }

    // Calculate exact time for tooltip (user's browser timezone)
    const exactDateTime = new Intl.DateTimeFormat(undefined, {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit',
      timeZoneName: 'short'
    }).format(date)
    setExactTime(exactDateTime)

    // Calculate relative time
    const updateRelativeTime = () => {
      const now = new Date()
      const diffMs = now - date
      const diffSecs = Math.floor(diffMs / 1000)
      const diffMins = Math.floor(diffSecs / 60)
      const diffHours = Math.floor(diffMins / 60)
      const diffDays = Math.floor(diffHours / 24)

      if (diffSecs < 60) {
        setRelativeTime('Just now')
      } else if (diffMins < 60) {
        setRelativeTime(`${diffMins} minute${diffMins > 1 ? 's' : ''} ago`)
      } else if (diffHours < 24) {
        setRelativeTime(`${diffHours} hour${diffHours > 1 ? 's' : ''} ago`)
      } else if (diffDays < 7) {
        setRelativeTime(`${diffDays} day${diffDays > 1 ? 's' : ''} ago`)
      } else {
        // For older dates, show the formatted date
        const formattedDate = new Intl.DateTimeFormat(undefined, {
          year: 'numeric',
          month: 'short',
          day: 'numeric'
        }).format(date)
        setRelativeTime(formattedDate)
      }
    }

    // Initial calculation
    updateRelativeTime()

    // Update every 15 seconds
    const intervalId = setInterval(updateRelativeTime, 15000)

    return () => clearInterval(intervalId)
  }, [timestamp, fallback])

  if (!timestamp || !exactTime) {
    return <span>{relativeTime}</span>
  }

  return (
    <span title={`Checked on ${exactTime}`}>
      {relativeTime}
    </span>
  )
}

export default RelativeTime
