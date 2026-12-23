import { useCallback, useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import {
  ArrowLeft,
  Check,
  RefreshCw,
  Store,
  XCircle,
} from 'lucide-react'
import { orderApi } from '../api/services'
import type { OrderResponse } from '../api/types'
import { useCart } from '../context/CartContext'
import { CANCELLABLE_STATUSES, ORDER_TIMELINE_STEPS } from '../lib/constants'
import { formatDateTime, formatPrice, formatShortOrderId, getStatusMeta } from '../lib/format'
import { Badge } from '../components/ui/Badge'
import { Button } from '../components/ui/Button'
import { ErrorBanner, Modal } from '../components/ui/Feedback'

export function OrderDetailPage() {
  const { orderId } = useParams<{ orderId: string }>()
  const { pushToast } = useCart()

  const [order, setOrder] = useState<OrderResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [refreshing, setRefreshing] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [cancelModalOpen, setCancelModalOpen] = useState(false)
  const [cancelling, setCancelling] = useState(false)

  const loadOrder = useCallback(
    async (silent = false) => {
      if (!orderId) return
      if (silent) setRefreshing(true)
      else setLoading(true)
      setError(null)
      try {
        const data = await orderApi.get(orderId)
        setOrder(data)
      } catch (err) {
        setError(err instanceof Error ? err.message : 'Unable to load order details.')
      } finally {
        setLoading(false)
        setRefreshing(false)
      }
    },
    [orderId]
  )

  useEffect(() => {
    void loadOrder()
  }, [loadOrder])

  // Poll active orders every 15s to reflect backend OrderStatusSimulator updates
  useEffect(() => {
    if (!order || order.status === 'DELIVERED' || order.status === 'CANCELLED') return
    const timer = window.setInterval(() => {
      void loadOrder(true)
    }, 15000)
    return () => window.clearInterval(timer)
  }, [order, loadOrder])

  const handleCancel = async () => {
    if (!order) return
    setCancelling(true)
    setError(null)
    try {
      const updated = await orderApi.cancel(order.orderId)
      setOrder(updated)
      setCancelModalOpen(false)
      pushToast('Order cancelled', 'info')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not cancel this order.')
      setCancelModalOpen(false)
    } finally {
      setCancelling(false)
    }
  }

  if (loading) {
    return (
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 pt-6 space-y-5">
        <div className="h-6 w-32 rounded skeleton" />
        <div className="h-44 rounded-2xl skeleton" />
        <div className="h-56 rounded-2xl skeleton" />
      </div>
    )
  }

  if (error && !order) {
    return (
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 pt-8 space-y-4">
        <Link
          to="/orders"
          className="inline-flex items-center gap-1.5 text-sm font-medium text-ink-secondary hover:text-ink"
        >
          <ArrowLeft className="h-4 w-4" />
          Back to orders
        </Link>
        <ErrorBanner message={error} onRetry={() => void loadOrder()} />
      </div>
    )
  }

  if (!order) return null

  const meta = getStatusMeta(order.status)
  const isCancelled = order.status === 'CANCELLED'
  const isDelivered = order.status === 'DELIVERED'
  const canCancel = CANCELLABLE_STATUSES.has(order.status)
  const activeIndex = ORDER_TIMELINE_STEPS.findIndex((s) => s.status === order.status)

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 pt-6 pb-10 space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <Link
            to="/orders"
            className="inline-flex items-center gap-1.5 text-xs font-semibold text-ink-secondary hover:text-ink mb-2"
          >
            <ArrowLeft className="h-3.5 w-3.5" />
            All orders
          </Link>
          <div className="flex flex-wrap items-center gap-2.5">
            <h1 className="font-display text-2xl sm:text-3xl font-extrabold text-ink">
              Order {formatShortOrderId(order.orderId)}
            </h1>
            <Badge tone={meta.tone}>{meta.label}</Badge>
          </div>
          <p className="mt-1 text-xs text-ink-muted tabular-nums">
            Placed {formatDateTime(order.createdAt)}
            {order.completedAt && ` · Completed ${formatDateTime(order.completedAt)}`}
          </p>
        </div>

        <div className="flex items-center gap-2">
          <Button
            variant="secondary"
            size="sm"
            loading={refreshing}
            onClick={() => void loadOrder(true)}
          >
            <RefreshCw className="h-3.5 w-3.5" />
            Refresh
          </Button>
          {canCancel && (
            <Button
              variant="outline"
              size="sm"
              className="text-danger border-danger/30 hover:bg-danger-soft"
              onClick={() => setCancelModalOpen(true)}
            >
              Cancel order
            </Button>
          )}
        </div>
      </div>

      {error && <ErrorBanner message={error} onDismiss={() => setError(null)} />}

      {/* Status Timeline */}
      <section className="rounded-2xl bg-surface border border-border card-shadow p-5 sm:p-6">
        {isCancelled ? (
          <div className="flex items-start gap-3 text-sm">
            <XCircle className="h-5 w-5 text-danger shrink-0 mt-0.5" />
            <div>
              <h2 className="font-display font-bold text-ink">This order was cancelled</h2>
              <p className="mt-1 text-xs text-ink-secondary">
                No further kitchen preparation or delivery steps will occur for this order.
              </p>
            </div>
          </div>
        ) : (
          <div className="space-y-4">
            <div className="flex items-center justify-between gap-2">
              <h2 className="font-display text-base font-bold text-ink">
                {isDelivered ? 'Order delivered' : 'Live order status'}
              </h2>
              {!isDelivered && (
                <span className="text-[11px] font-medium text-ink-muted">
                  Auto-updates every 15s
                </span>
              )}
            </div>

            <ol className="grid grid-cols-1 sm:grid-cols-5 gap-4 sm:gap-2 pt-2">
              {ORDER_TIMELINE_STEPS.map((step, idx) => {
                const completed = activeIndex > idx || (isDelivered && idx === ORDER_TIMELINE_STEPS.length - 1)
                const current = activeIndex === idx && !isDelivered

                return (
                  <li key={step.status} className="relative flex sm:flex-col items-start sm:items-center gap-3 sm:gap-2 sm:text-center">
                    {idx < ORDER_TIMELINE_STEPS.length - 1 && (
                      <span
                        aria-hidden="true"
                        className={`hidden sm:block absolute top-4 left-[calc(50%+16px)] right-[calc(-50%+16px)] h-0.5 ${
                          activeIndex > idx ? 'bg-accent' : 'bg-border'
                        }`}
                      />
                    )}
                    <span
                      className={`relative z-10 inline-flex items-center justify-center w-8 h-8 rounded-full border-2 text-xs font-bold shrink-0 transition-colors ${
                        completed
                          ? 'bg-accent border-accent text-accent-ink'
                          : current
                          ? 'bg-accent-soft border-accent text-accent'
                          : 'bg-surface border-border text-ink-muted'
                      }`}
                    >
                      {completed ? <Check className="h-4 w-4" strokeWidth={2.5} /> : idx + 1}
                    </span>
                    <div className="min-w-0">
                      <p
                        className={`text-xs font-bold ${
                          completed || current ? 'text-ink' : 'text-ink-muted'
                        }`}
                      >
                        {step.label}
                      </p>
                      <p className="text-[11px] text-ink-muted">{step.description}</p>
                    </div>
                  </li>
                )
              })}
            </ol>
          </div>
        )}
      </section>

      {/* Receipt / Items */}
      <section className="rounded-2xl bg-surface border border-border card-shadow p-5 sm:p-6 space-y-4">
        <div className="flex items-center gap-3 pb-4 border-b border-border">
          <span className="inline-flex items-center justify-center w-9 h-9 rounded-lg bg-accent-soft text-accent">
            <Store className="h-4 w-4" />
          </span>
          <div>
            <h2 className="font-display text-base font-bold text-ink">
              {order.restaurantName || 'Restaurant'}
            </h2>
            <p className="text-xs text-ink-muted">Order reference: {order.orderId}</p>
          </div>
        </div>

        <ul className="divide-y divide-border">
          {order.items.map((item) => (
            <li key={item.dishId} className="py-3 flex items-center justify-between gap-4 text-sm">
              <div className="min-w-0">
                <p className="font-medium text-ink">
                  <span className="font-bold tabular-nums mr-1.5">{item.quantity}×</span>
                  {item.name}
                </p>
                <p className="text-xs text-ink-muted tabular-nums">
                  {formatPrice(item.unitPrice)} each
                </p>
              </div>
              <span className="font-semibold text-ink tabular-nums shrink-0">
                {formatPrice(item.subtotal)}
              </span>
            </li>
          ))}
        </ul>

        <div className="pt-3 border-t border-border flex items-center justify-between">
          <span className="text-sm font-semibold text-ink-secondary">Total paid</span>
          <span className="text-lg font-extrabold text-ink tabular-nums">
            {formatPrice(order.totalAmount)}
          </span>
        </div>
      </section>

      <Modal
        open={cancelModalOpen}
        title="Cancel this order?"
        description="Once cancelled, this order cannot be resumed. Cancellation is only allowed while the order is placed, accepted, or preparing."
        onClose={() => setCancelModalOpen(false)}
        footer={
          <>
            <Button variant="secondary" size="sm" onClick={() => setCancelModalOpen(false)}>
              Keep order
            </Button>
            <Button
              variant="danger"
              size="sm"
              loading={cancelling}
              onClick={() => void handleCancel()}
            >
              Confirm cancellation
            </Button>
          </>
        }
      />
    </div>
  )
}
