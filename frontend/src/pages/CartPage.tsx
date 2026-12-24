import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import {
  AlertTriangle,
  ArrowLeft,
  CheckCircle2,
  Clock,
  Minus,
  Plus,
  RefreshCw,
  ShieldCheck,
  ShoppingBag,
  Store,
  Trash2,
} from 'lucide-react'
import { ApiError } from '../api/client'
import { orderApi } from '../api/services'
import type { OrderPreviewResponse } from '../api/types'
import { useCart } from '../context/CartContext'
import { formatPrice } from '../lib/format'
import { Button } from '../components/ui/Button'
import { EmptyState, ErrorBanner, Modal } from '../components/ui/Feedback'

export function CartPage() {
  const {
    cart,
    loading: cartLoading,
    mutating,
    error: cartError,
    clearError: clearCartError,
    updateQuantity,
    removeItem,
    clearCart,
    refreshCart,
    pushToast,
  } = useCart()
  const navigate = useNavigate()

  const [preview, setPreview] = useState<OrderPreviewResponse | null>(null)
  const [previewLoading, setPreviewLoading] = useState(false)
  const [previewError, setPreviewError] = useState<string | null>(null)
  const [highValueAck, setHighValueAck] = useState(false)
  const [placing, setPlacing] = useState(false)
  const [clearModalOpen, setClearModalOpen] = useState(false)
  const [secondsLeft, setSecondsLeft] = useState<number | null>(null)

  // Invalidate preview whenever cart revision changes
  useEffect(() => {
    if (preview && cart && preview.cartRevision !== cart.revision) {
      setPreview(null)
      setHighValueAck(false)
    }
  }, [cart, preview])

  // Track preview expiry countdown
  useEffect(() => {
    if (!preview?.expiresAt) {
      setSecondsLeft(null)
      return
    }
    const tick = () => {
      const expiresAt = preview.expiresAt
      const hasTimezone = /(?:Z|[+-]\d{2}:\d{2})$/i.test(expiresAt)

      const target = new Date(
        hasTimezone ? expiresAt : `${expiresAt}Z`
      ).getTime()
      if (Number.isNaN(target)) {
        setSecondsLeft(null)
        return
      }
      const remaining = Math.max(0, Math.floor((target - Date.now()) / 1000))
      setSecondsLeft(remaining)
    }
    tick()
    const interval = window.setInterval(tick, 1000)
    return () => window.clearInterval(interval)
  }, [preview?.expiresAt])

  const handlePreview = async () => {
    setPreviewLoading(true)
    setPreviewError(null)
    setHighValueAck(false)
    try {
      const result = await orderApi.preview()
      setPreview(result)
    } catch (err) {
      setPreviewError(err instanceof Error ? err.message : 'Unable to generate order preview.')
    } finally {
      setPreviewLoading(false)
    }
  }

  const handlePlaceOrder = async () => {
    if (!preview) return
    if (preview.requiresAdditionalConfirmation && !highValueAck) {
      setPreviewError('Please acknowledge the high-value order total before placing your order.')
      return
    }

    setPlacing(true)
    setPreviewError(null)
    try {
      const order = await orderApi.place({
        confirmationId: preview.confirmationId,
        highValueAcknowledgement: preview.requiresAdditionalConfirmation ? highValueAck : false,
      })
      setPreview(null)
      setHighValueAck(false)
      await refreshCart()
      pushToast('Order placed successfully', 'success')
      navigate(`/orders/${order.orderId}`, { replace: true })
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Could not place your order.'
      setPreviewError(message)
      if (err instanceof ApiError && err.status === 409) {
        await refreshCart()
        setPreview(null)
      }
    } finally {
      setPlacing(false)
    }
  }

  const items = cart?.items ?? []
  const hasItems = items.length > 0
  const isExpired = secondsLeft === 0

  const formatCountdown = (totalSeconds: number) => {
    const mins = Math.floor(totalSeconds / 60)
    const secs = totalSeconds % 60
    return `${mins}:${String(secs).padStart(2, '0')}`
  }

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 pt-6 pb-10 space-y-6">
      <div className="flex items-center justify-between gap-4">
        <div>
          <Link
            to="/"
            className="inline-flex items-center gap-1.5 text-xs font-semibold text-ink-secondary hover:text-ink mb-2"
          >
            <ArrowLeft className="h-3.5 w-3.5" />
            Continue browsing
          </Link>
          <h1 className="font-display text-2xl sm:text-3xl font-extrabold text-ink">
            Cart &amp; Checkout
          </h1>
        </div>
        {hasItems && (
          <Button
            variant="ghost"
            size="sm"
            onClick={() => setClearModalOpen(true)}
            className="text-ink-muted hover:text-danger"
          >
            <Trash2 className="h-4 w-4" />
            Clear cart
          </Button>
        )}
      </div>

      {cartError && <ErrorBanner message={cartError} onDismiss={clearCartError} />}

      {cartLoading && !cart ? (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
          <div className="lg:col-span-7 space-y-3">
            <div className="h-24 rounded-xl skeleton" />
            <div className="h-24 rounded-xl skeleton" />
          </div>
          <div className="lg:col-span-5 h-64 rounded-2xl skeleton" />
        </div>
      ) : !hasItems ? (
        <div className="rounded-2xl bg-surface border border-border card-shadow">
          <EmptyState
            icon={<ShoppingBag className="h-5 w-5" />}
            title="Your cart is empty"
            description="Explore local restaurants and add your favourite dishes to review and place an order."
            action={
              <Button variant="primary" onClick={() => navigate('/')}>
                Explore restaurants
              </Button>
            }
          />
        </div>
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
          {/* Left: Cart items */}
          <section className="lg:col-span-7 rounded-2xl bg-surface border border-border card-shadow p-5 sm:p-6 space-y-4">
            {cart?.restaurant && (
              <div className="flex items-center justify-between gap-3 pb-4 border-b border-border">
                <div className="flex items-center gap-3 min-w-0">
                  <span className="inline-flex items-center justify-center w-10 h-10 rounded-xl bg-accent-soft text-accent shrink-0">
                    <Store className="h-5 w-5" />
                  </span>
                  <div className="min-w-0">
                    <Link
                      to={`/restaurants/${cart.restaurant.id}`}
                      className="text-base font-bold text-ink hover:text-accent transition-colors truncate block"
                    >
                      {cart.restaurant.name}
                    </Link>
                    <p className="text-xs text-ink-muted">
                      {cart.restaurant.cuisine} · {cart.restaurant.city}
                    </p>
                  </div>
                </div>
                <Link
                  to={`/restaurants/${cart.restaurant.id}`}
                  className="text-xs font-semibold text-accent hover:text-accent-hover whitespace-nowrap"
                >
                  Add more
                </Link>
              </div>
            )}

            <ul className="divide-y divide-border">
              {items.map((item) => (
                <li key={item.id} className="py-4 flex items-center justify-between gap-4">
                  <div className="min-w-0 flex-1">
                    <p className="text-sm font-bold text-ink">{item.name}</p>
                    <p className="mt-0.5 text-xs text-ink-muted tabular-nums">
                      {formatPrice(item.unitPrice)} each
                    </p>
                  </div>

                  <div className="flex items-center gap-3 sm:gap-4 shrink-0">
                    <div className="inline-flex items-center rounded-lg border border-border bg-bg">
                      <button
                        type="button"
                        disabled={mutating || placing}
                        onClick={() => void updateQuantity(item.id, item.quantity - 1)}
                        aria-label={`Decrease quantity of ${item.name}`}
                        className="w-8 h-8 inline-flex items-center justify-center text-ink-secondary hover:text-ink hover:bg-surface-muted rounded-l-lg disabled:opacity-40"
                      >
                        <Minus className="h-3.5 w-3.5" />
                      </button>
                      <span className="w-7 text-center text-xs font-bold tabular-nums text-ink">
                        {item.quantity}
                      </span>
                      <button
                        type="button"
                        disabled={mutating || placing}
                        onClick={() => void updateQuantity(item.id, item.quantity + 1)}
                        aria-label={`Increase quantity of ${item.name}`}
                        className="w-8 h-8 inline-flex items-center justify-center text-ink-secondary hover:text-ink hover:bg-surface-muted rounded-r-lg disabled:opacity-40"
                      >
                        <Plus className="h-3.5 w-3.5" />
                      </button>
                    </div>

                    <span className="w-20 text-right text-sm font-bold text-ink tabular-nums">
                      {formatPrice(item.subtotal)}
                    </span>

                    <button
                      type="button"
                      disabled={mutating || placing}
                      onClick={() => void removeItem(item.id)}
                      aria-label={`Remove ${item.name}`}
                      className="p-1.5 rounded-lg text-ink-muted hover:text-danger hover:bg-danger-soft transition-colors disabled:opacity-40"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </li>
              ))}
            </ul>

            <div className="pt-3 border-t border-border flex items-center justify-between text-sm">
              <span className="text-ink-secondary font-medium">
                Cart subtotal ({cart?.itemCount ?? 0} {(cart?.itemCount ?? 0) === 1 ? 'item' : 'items'})
              </span>
              <span className="text-base font-extrabold text-ink tabular-nums">
                {formatPrice(cart?.totalAmount ?? 0)}
              </span>
            </div>
          </section>

          {/* Right: Server Order Preview & Confirmation */}
          <aside className="lg:col-span-5 rounded-2xl bg-surface border border-border card-shadow p-5 sm:p-6 space-y-5 sticky top-24">
            <div className="flex items-start justify-between gap-2">
              <div>
                <h2 className="font-display text-lg font-bold text-ink">Order confirmation</h2>
                <p className="mt-1 text-xs text-ink-secondary leading-relaxed">
                  Request a server-verified preview before confirming your order.
                </p>
              </div>
              <ShieldCheck className="h-5 w-5 text-veg shrink-0 mt-0.5" />
            </div>

            {previewError && (
              <ErrorBanner
                message={previewError}
                onDismiss={() => setPreviewError(null)}
              />
            )}

            {!preview ? (
              <div className="space-y-4 pt-2 border-t border-border">
                <div className="flex items-center justify-between text-sm">
                  <span className="text-ink-secondary">Estimated subtotal</span>
                  <span className="font-bold text-ink tabular-nums">
                    {formatPrice(cart?.totalAmount ?? 0)}
                  </span>
                </div>
                <p className="text-xs text-ink-muted leading-relaxed">
                  Preview locks the latest prices, verifies your restaurant is open, and checks all
                  dietary and allergen restrictions before you confirm.
                </p>
                <Button
                  variant="primary"
                  size="lg"
                  loading={previewLoading}
                  className="w-full"
                  onClick={() => void handlePreview()}
                >
                  Generate order preview
                </Button>
              </div>
            ) : (
              <div className="space-y-4 pt-3 border-t border-border animate-fade-in">
                <div className="flex items-center justify-between gap-2 text-xs">
                  <span className="inline-flex items-center gap-1.5 font-semibold text-veg">
                    <CheckCircle2 className="h-4 w-4" />
                    Preview verified
                  </span>
                  {secondsLeft !== null && (
                    <span
                      className={`inline-flex items-center gap-1 font-semibold tabular-nums ${
                        isExpired ? 'text-danger' : secondsLeft < 60 ? 'text-warning' : 'text-ink-muted'
                      }`}
                    >
                      <Clock className="h-3.5 w-3.5" />
                      {isExpired ? 'Expired' : `Expires in ${formatCountdown(secondsLeft)}`}
                    </span>
                  )}
                </div>

                <div className="rounded-xl bg-surface-muted p-3.5 space-y-2">
                  <p className="text-xs font-bold text-ink">{preview.restaurantName}</p>
                  <ul className="space-y-1.5">
                    {preview.items.map((item) => (
                      <li
                        key={item.dishId}
                        className="flex items-center justify-between gap-2 text-xs text-ink-secondary"
                      >
                        <span className="truncate">
                          {item.quantity}× {item.name}
                        </span>
                        <span className="tabular-nums font-medium text-ink shrink-0">
                          {formatPrice(item.subtotal, preview.currency)}
                        </span>
                      </li>
                    ))}
                  </ul>
                  <div className="pt-2 border-t border-border flex items-center justify-between">
                    <span className="text-xs font-semibold text-ink-secondary">
                      Verified total ({preview.currency})
                    </span>
                    <span className="text-lg font-extrabold text-ink tabular-nums">
                      {formatPrice(preview.totalAmount, preview.currency)}
                    </span>
                  </div>
                </div>

                {preview.requiresAdditionalConfirmation && (
                  <label className="flex items-start gap-2.5 rounded-xl bg-warning-soft border border-warning/30 p-3.5 cursor-pointer">
                    <input
                      type="checkbox"
                      checked={highValueAck}
                      onChange={(e) => setHighValueAck(e.target.checked)}
                      className="mt-0.5 h-4 w-4 accent-accent rounded"
                    />
                    <span className="text-xs text-ink-secondary leading-relaxed">
                      <span className="inline-flex items-center gap-1 font-bold text-warning mr-1">
                        <AlertTriangle className="h-3.5 w-3.5" />
                        High-value order:
                      </span>
                      I explicitly confirm placing this order for{' '}
                      <strong className="text-ink tabular-nums">
                        {formatPrice(preview.totalAmount, preview.currency)}
                      </strong>
                      .
                    </span>
                  </label>
                )}

                <div className="space-y-2">
                  <Button
                    variant="primary"
                    size="lg"
                    loading={placing}
                    disabled={
                      isExpired ||
                      (preview.requiresAdditionalConfirmation && !highValueAck)
                    }
                    className="w-full"
                    onClick={() => void handlePlaceOrder()}
                  >
                    Place order · {formatPrice(preview.totalAmount, preview.currency)}
                  </Button>

                  <Button
                    variant="ghost"
                    size="sm"
                    loading={previewLoading}
                    disabled={placing}
                    className="w-full text-ink-secondary"
                    onClick={() => void handlePreview()}
                  >
                    <RefreshCw className="h-3.5 w-3.5" />
                    Refresh preview
                  </Button>
                </div>
              </div>
            )}
          </aside>
        </div>
      )}

      <Modal
        open={clearModalOpen}
        title="Clear your cart?"
        description="This removes all items currently in your cart. You can add dishes again anytime."
        onClose={() => setClearModalOpen(false)}
        footer={
          <>
            <Button variant="secondary" size="sm" onClick={() => setClearModalOpen(false)}>
              Keep items
            </Button>
            <Button
              variant="danger"
              size="sm"
              loading={mutating}
              onClick={async () => {
                await clearCart()
                setPreview(null)
                setClearModalOpen(false)
              }}
            >
              Clear cart
            </Button>
          </>
        }
      />
    </div>
  )
}
