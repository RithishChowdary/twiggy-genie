import { useEffect, type ReactNode } from 'react'
import { AlertCircle, CheckCircle2, Info, X } from 'lucide-react'
import { Button } from './Button'
import { useCart } from '../../context/CartContext'

export function Modal({
  open,
  title,
  description,
  onClose,
  children,
  footer,
}: {
  open: boolean
  title: string
  description?: string
  onClose: () => void
  children?: ReactNode
  footer?: ReactNode
}) {
  useEffect(() => {
    if (!open) return
    const handleKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose()
    }
    window.addEventListener('keydown', handleKey)
    return () => window.removeEventListener('keydown', handleKey)
  }, [open, onClose])

  if (!open) return null

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4"
      role="dialog"
      aria-modal="true"
      aria-labelledby="modal-title"
    >
      <div
        className="absolute inset-0 bg-(--overlay) backdrop-blur-[2px]"
        onClick={onClose}
      />
      <div className="relative z-10 w-full max-w-md rounded-2xl bg-surface-elevated border border-border elevation-lg animate-fade-in">
        <div className="flex items-start justify-between gap-4 px-5 pt-5 pb-3">
          <div>
            <h3 id="modal-title" className="text-base font-bold text-ink">
              {title}
            </h3>
            {description && (
              <p className="mt-1 text-sm text-ink-secondary leading-relaxed">{description}</p>
            )}
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close dialog"
            className="p-1.5 rounded-lg text-ink-muted hover:text-ink hover:bg-surface-muted transition-colors"
          >
            <X className="h-4 w-4" />
          </button>
        </div>
        {children && <div className="px-5 py-2">{children}</div>}
        {footer && (
          <div className="flex items-center justify-end gap-2 px-5 pt-3 pb-5">{footer}</div>
        )}
      </div>
    </div>
  )
}

export function ErrorBanner({
  message,
  onRetry,
  onDismiss,
  className = '',
}: {
  message: string
  onRetry?: () => void
  onDismiss?: () => void
  className?: string
}) {
  return (
    <div
      role="alert"
      className={`flex items-start gap-3 rounded-xl border border-danger/25 bg-danger-soft px-4 py-3 text-sm text-ink ${className}`}
    >
      <AlertCircle className="h-4 w-4 text-danger shrink-0 mt-0.5" />
      <p className="flex-1 text-ink-secondary leading-snug">{message}</p>
      <div className="flex items-center gap-1.5 shrink-0">
        {onRetry && (
          <Button variant="outline" size="sm" onClick={onRetry}>
            Retry
          </Button>
        )}
        {onDismiss && (
          <button
            type="button"
            onClick={onDismiss}
            aria-label="Dismiss error"
            className="p-1 rounded-md text-ink-muted hover:text-ink hover:bg-surface/60"
          >
            <X className="h-3.5 w-3.5" />
          </button>
        )}
      </div>
    </div>
  )
}

export function EmptyState({
  icon,
  title,
  description,
  action,
}: {
  icon: ReactNode
  title: string
  description: string
  action?: ReactNode
}) {
  return (
    <div className="flex flex-col items-center justify-center text-center py-14 px-6">
      <div className="flex items-center justify-center w-12 h-12 rounded-full bg-surface-muted text-ink-muted mb-4">
        {icon}
      </div>
      <h3 className="text-base font-bold text-ink">{title}</h3>
      <p className="mt-1.5 text-sm text-ink-secondary max-w-sm leading-relaxed">{description}</p>
      {action && <div className="mt-5">{action}</div>}
    </div>
  )
}

export function RestaurantGridSkeleton({ count = 6 }: { count?: number }) {
  return (
    <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-x-6 gap-y-8">
      {Array.from({ length: count }).map((_, idx) => (
        <div key={idx} className="space-y-3">
          <div className="aspect-[16/10] w-full rounded-xl skeleton" />
          <div className="flex justify-between gap-4">
            <div className="h-5 w-2/3 rounded skeleton" />
            <div className="h-5 w-12 rounded skeleton" />
          </div>
          <div className="h-4 w-1/2 rounded skeleton" />
        </div>
      ))}
    </div>
  )
}

export function ToastContainer() {
  const { toasts, dismissToast } = useCart()
  if (toasts.length === 0) return null

  return (
    <div
      className="fixed bottom-20 md:bottom-5 left-1/2 -translate-x-1/2 z-50 flex flex-col gap-2 w-[calc(100%-2rem)] max-w-sm pointer-events-none"
      aria-live="polite"
    >
      {toasts.map((toast) => {
        const Icon =
          toast.tone === 'success'
            ? CheckCircle2
            : toast.tone === 'error'
            ? AlertCircle
            : Info
        const iconColor =
          toast.tone === 'success'
            ? 'text-success'
            : toast.tone === 'error'
            ? 'text-danger'
            : 'text-info'
        return (
          <div
            key={toast.id}
            className="pointer-events-auto flex items-center gap-2.5 rounded-xl bg-surface-elevated border border-border elevation-md px-4 py-3 text-sm text-ink animate-fade-in"
          >
            <Icon className={`h-4 w-4 shrink-0 ${iconColor}`} />
            <span className="flex-1 text-[13px] font-medium leading-snug">{toast.message}</span>
            <button
              type="button"
              onClick={() => dismissToast(toast.id)}
              aria-label="Dismiss notification"
              className="p-0.5 text-ink-muted hover:text-ink"
            >
              <X className="h-3.5 w-3.5" />
            </button>
          </div>
        )
      })}
    </div>
  )
}
