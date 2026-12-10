import React from 'react'

const Checkbox = ({
  label,
  error,
  id,
  className = '',
  checked,
  onChange,
  ...props
}) => {
  const checkboxId = id || `checkbox-${Math.random().toString(36).substr(2, 9)}`

  return (
    <div className="flex items-start">
      <div className="flex items-center h-5">
        <input
          id={checkboxId}
          type="checkbox"
          checked={checked}
          onChange={onChange}
          className={`
            w-4 h-4 rounded border-gray-300
            text-accent focus:ring-accent focus:ring-2
            ${error ? 'border-error focus:ring-error' : ''}
            cursor-pointer
            transition-all duration-200
            ${className}
          `}
          {...props}
        />
      </div>
      {label && (
        <div className="ml-3 text-sm">
          <label
            htmlFor={checkboxId}
            className="font-medium text-gray-700 cursor-pointer select-none"
          >
            {label}
          </label>
          {error && (
            <p className="mt-0.5 text-error">{error}</p>
          )}
        </div>
      )}
    </div>
  )
}

export default Checkbox
