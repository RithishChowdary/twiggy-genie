import { useEffect } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { ArrowRight, Minus, Plus, ShoppingBag, Store, Trash2, X } from 'lucide-react'
import { useCart } from '../../context/CartContext'
import { formatPrice } from '../../lib/format'
import { Button } from '../ui/Button'
import { EmptyState, ErrorBanner } from '../ui/Feedback'

export function CartDrawer() {
  const {
    cart,
    drawerOpen,
    setDrawerOpen,
    mutating,
    error,
    clearError,
    updateQuantity,
    removeItem,
    clearCart,
  } = useCart()
  const navigate = useNavigate()

  useEffect(() => {
    if (!drawerOpen) return
    const handleEscape = (e: KeyboardEvent) => {
      if (e.key === 'Escape') setDrawerOpen(false)
    }
    window.addEventListener('keydown', handleEscape)
    return () => window.removeEventListener('keydown', handleEscape)
  }, [drawerOpen, setDrawerOpen])

  if (!drawerOpen) return null

  const items = cart?.items ?? []
  const hasItems = items.length > 0

  return (
    <div
      className="fixed inset-0 z-50 flex justify-end"
      role="dialog"
      aria-modal="true"
      aria-label="Shopping cart"
    >
      <div
        className="absolute inset-0 bg-(--overlay) backdrop-blur-[2px]"
        onClick={() => setDrawerOpen(false)}
      />

      <aside className="relative z-10 w-full max-w-md h-full bg-surface-elevated border-l border-border elevation-lg flex flex-col animate-fade-in">
        <div className="flex items-center justify-between px-5 h-16 border-b border-border shrink-0">
          <div className="flex items-center gap-2">
            <ShoppingBag className="h-4 w-4 text-accent" />
            <h2 className="text-base font-bold text-ink">Your cart</h2>
            {cart && cart.itemCount > 0 && (
              <span className="text-xs font-medium text-ink-muted tabular-nums">
                ({cart.itemCount} {cart.itemCount === 1 ? 'item' : 'items'})
              </span>
            )}
          </div>
          <button
            type="button"
            onClick={() => setDrawerOpen(false)}
            aria-label="Close cart"
            className="p-1.5 rounded-lg text-ink-muted hover:text-ink hover:bg-surface-muted transition-colors"
          >
            <X className="h-4 w-4" />
          </button>
        </div>

        <div className="flex-1 overflow-y-auto px-5 py-4">
          {error && (
            <ErrorBanner message={error} onDismiss={clearError} className="mb-4" />
          )}

          {!hasItems ? (
            <EmptyState
              icon={<ShoppingBag className="h-5 w-5" />}
              title="Your cart is empty"
              description="Browse restaurants nearby and add dishes you like to get started."
              action={
                <Button
                  variant="primary"
                  size="sm"
                  onClick={() => {
                    setDrawerOpen(false)
                    navigate('/')
                  }}
                >
                  Browse restaurants
                </Button>
              }
            />
          ) : (
            <div className="space-y-4">
              {cart?.restaurant && (
                <Link
                  to={`/restaurants/${cart.restaurant.id}`}
                  onClick={() => setDrawerOpen(false)}
                  className="flex items-center gap-3 pb-3 border-b border-border group"
                >
                  <span className="inline-flex items-center justify-center w-9 h-9 rounded-lg bg-accent-soft text-accent shrink-0">
                    <Store className="h-4 w-4" />
                  </span>
                  <div className="min-w-0 flex-1">
                    <p className="text-sm font-bold text-ink truncate group-hover:text-accent transition-colors">
                      {cart.restaurant.name}
                    </p>
                    <p className="text-xs text-ink-muted truncate">
                      {cart.restaurant.cuisine} · {cart.restaurant.city}
                    </p>
                  </div>
                </Link>
              )}

              <ul className="divide-y divide-border">
                {items.map((item) => (
                  <li key={item.id} className="py-3.5 flex items-start justify-between gap-3">
                    <div className="min-w-0 flex-1">
                      <p className="text-sm font-semibold text-ink leading-snug">{item.name}</p>
                      <p className="mt-0.5 text-xs text-ink-muted tabular-nums">
                        {formatPrice(item.unitPrice)} each
                      </p>
                    </div>

                    <div className="flex flex-col items-end gap-2 shrink-0">
                      <span className="text-sm font-semibold text-ink tabular-nums">
                        {formatPrice(item.subtotal)}
                      </span>
                      <div className="inline-flex items-center gap-1 rounded-lg border border-border bg-surface">
                        <button
                          type="button"
                          disabled={mutating}
                          onClick={() => void updateQuantity(item.id, item.quantity - 1)}
                          aria-label={`Decrease quantity of ${item.name}`}
                          className="w-7 h-7 inline-flex items-center justify-center text-ink-secondary hover:text-ink hover:bg-surface-muted rounded-l-lg disabled:opacity-40"
                        >
                          <Minus className="h-3 w-3" />
                        </button>
                        <span className="w-6 text-center text-xs font-bold tabular-nums text-ink">
                          {item.quantity}
                        </span>
                        <button
                          type="button"
                          disabled={mutating}
                          onClick={() => void updateQuantity(item.id, item.quantity + 1)}
                          aria-label={`Increase quantity of ${item.name}`}
                          className="w-7 h-7 inline-flex items-center justify-center text-ink-secondary hover:text-ink hover:bg-surface-muted rounded-r-lg disabled:opacity-40"
                        >
                          <Plus className="h-3 w-3" />
                        </button>
                      </div>
                      <button
                        type="button"
                        disabled={mutating}
                        onClick={() => void removeItem(item.id)}
                        className="inline-flex items-center gap-1 text-[11px] font-medium text-ink-muted hover:text-danger transition-colors disabled:opacity-40"
                      >
                        <Trash2 className="h-3 w-3" />
                        Remove
                      </button>
                    </div>
                  </li>
                ))}
              </ul>

              <button
                type="button"
                disabled={mutating}
                onClick={() => void clearCart()}
                className="text-xs font-medium text-ink-muted hover:text-danger transition-colors"
              >
                Clear cart
              </button>
            </div>
          )}
        </div>

        {hasItems && cart && (
          <div className="px-5 py-4 border-t border-border bg-surface shrink-0 space-y-3">
            <div className="flex items-center justify-between text-sm">
              <span className="text-ink-secondary">Subtotal</span>
              <span className="text-base font-bold text-ink tabular-nums">
                {formatPrice(cart.totalAmount)}
              </span>
            </div>
            <p className="text-[11px] text-ink-muted">
              Final total and dietary compatibility are verified by the server during checkout preview.
            </p>
            <Button
              variant="primary"
              size="lg"
              className="w-full"
              onClick={() => {
                setDrawerOpen(false)
                navigate('/cart')
              }}
            >
              Review &amp; checkout
              <ArrowRight className="h-4 w-4" />
            </Button>
          </div>
        )}
      </aside>
    </div>
  )
}
