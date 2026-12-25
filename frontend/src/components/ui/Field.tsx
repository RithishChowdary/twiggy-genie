import { forwardRef, useState, type InputHTMLAttributes, type SelectHTMLAttributes } from 'react'
import { Eye, EyeOff } from 'lucide-react'

export interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
  label?: string
  error?: string
  hint?: string
}

export const Input = forwardRef<HTMLInputElement, InputProps>(
  ({ label, error, hint, id, type, className = '', ...props }, ref) => {
    const [passwordVisible, setPasswordVisible] = useState(false)
    const inputId = id || (label ? label.toLowerCase().replace(/\s+/g, '-') : undefined)
    return (
      <div className="w-full">
        {label && (
          <label
            htmlFor={inputId}
            className="block text-xs font-semibold text-ink-secondary mb-1.5"
          >
            {label}
          </label>
        )}
        <div className={type === 'password' ? 'relative' : undefined}>
          <input
            ref={ref}
            id={inputId}
            type={type === 'password' ? (passwordVisible ? 'text' : 'password') : type}
            className={`w-full h-10 px-3 rounded-lg bg-surface text-ink placeholder:text-ink-muted text-sm border transition-colors duration-150 focus:outline-none focus:ring-2 focus:ring-accent/25 focus:border-accent ${
              error ? 'border-danger' : 'border-border hover:border-border-strong'
            } ${type === 'password' ? 'pr-10' : ''} ${className}`}
            {...props}
          />
          {type === 'password' && (
            <button
              type="button"
              onClick={() => setPasswordVisible((visible) => !visible)}
              className="absolute inset-y-0 right-0 flex w-10 items-center justify-center text-ink-muted hover:text-ink"
              aria-label={passwordVisible ? 'Hide password' : 'Show password'}
              aria-pressed={passwordVisible}
            >
              {passwordVisible ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
            </button>
          )}
        </div>
        {error && <p className="mt-1 text-xs text-danger">{error}</p>}
        {!error && hint && <p className="mt-1 text-xs text-ink-muted">{hint}</p>}
      </div>
    )
  }
)

Input.displayName = 'Input'

export interface SelectProps extends SelectHTMLAttributes<HTMLSelectElement> {
  label?: string
  error?: string
}

export const Select = forwardRef<HTMLSelectElement, SelectProps>(
  ({ label, error, id, className = '', children, ...props }, ref) => {
    const selectId = id || (label ? label.toLowerCase().replace(/\s+/g, '-') : undefined)
    return (
      <div className="w-full">
        {label && (
          <label
            htmlFor={selectId}
            className="block text-xs font-semibold text-ink-secondary mb-1.5"
          >
            {label}
          </label>
        )}
        <select
          ref={ref}
          id={selectId}
          className={`w-full h-10 px-3 rounded-lg bg-surface text-ink text-sm border transition-colors duration-150 focus:outline-none focus:ring-2 focus:ring-accent/25 focus:border-accent ${
            error ? 'border-danger' : 'border-border hover:border-border-strong'
          } ${className}`}
          {...props}
        >
          {children}
        </select>
        {error && <p className="mt-1 text-xs text-danger">{error}</p>}
      </div>
    )
  }
)

Select.displayName = 'Select'
