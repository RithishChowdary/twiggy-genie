import { useCallback, useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { ChevronRight, ReceiptText, RefreshCw, Store } from 'lucide-react'
import { orderApi } from '../api/services'
import type { OrderResponse } from '../api/types'
import { formatDateTime, formatPrice, formatShortOrderId, getStatusMeta } from '../lib/format'
import { Badge } from '../components/ui/Badge'
import { Button } from '../components/ui/Button'
import { EmptyState, ErrorBanner } from '../components/ui/Feedback'

export function OrdersPage() {
  const navigate = useNavigate()
  const [orders, setOrders] = useState<OrderResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [refreshing, setRefreshing] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const loadOrders = useCallback(async (isRefresh = false) => {
    if (isRefresh) setRefreshing(true)
    else setLoading(true)
    setError(null)
    try {
      const data = await orderApi.list()
      setOrders(data)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load your orders.')
    } finally {
      setLoading(false)
      setRefreshing(false)
    }
  }, [])

  useEffect(() => {
    void loadOrders()
  }, [loadOrders])

  return (
    <div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 pt-6 pb-10 space-y-6">
      <div className="flex items-end justify-between gap-4">
        <div>
          <h1 className="font-display text-2xl sm:text-3xl font-extrabold text-ink">Orders</h1>
          <p className="mt-1 text-sm text-ink-secondary">
            Track active deliveries and review past orders.
          </p>
        </div>
        <Button
          variant="secondary"
          size="sm"
          loading={refreshing}
          onClick={() => void loadOrders(true)}
        >
          <RefreshCw className="h-3.5 w-3.5" />
          Refresh
        </Button>
      </div>

      {error && <ErrorBanner message={error} onRetry={() => void loadOrders()} />}

      {loading ? (
        <div className="space-y-3">
          {Array.from({ length: 4 }).map((_, idx) => (
            <div key={idx} className="h-24 rounded-2xl skeleton" />
          ))}
        </div>
      ) : orders.length === 0 ? (
        <div className="rounded-2xl bg-surface border border-border card-shadow">
          <EmptyState
            icon={<ReceiptText className="h-5 w-5" />}
            title="No orders yet"
            description="Once you place an order, you can follow every step from kitchen prep to delivery right here."
            action={
              <Button variant="primary" onClick={() => navigate('/')}>
                Browse restaurants
              </Button>
            }
          />
        </div>
      ) : (
        <div className="divide-y divide-border rounded-2xl bg-surface border border-border card-shadow overflow-hidden">
          {orders.map((order) => {
            const meta = getStatusMeta(order.status)
            const itemSummary = order.items
              .map((item) => `${item.quantity}× ${item.name}`)
              .join(', ')

            return (
              <Link
                key={order.orderId}
                to={`/orders/${order.orderId}`}
                className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 p-5 hover:bg-surface-muted/60 transition-colors group"
              >
                <div className="flex items-start gap-3.5 min-w-0 flex-1">
                  <span className="inline-flex items-center justify-center w-10 h-10 rounded-xl bg-surface-muted text-ink-secondary shrink-0 mt-0.5">
                    <Store className="h-5 w-5" />
                  </span>
                  <div className="min-w-0 flex-1 space-y-1">
                    <div className="flex flex-wrap items-center gap-2">
                      <h2 className="font-display text-[15px] font-bold text-ink truncate group-hover:text-accent transition-colors">
                        {order.restaurantName || 'Restaurant order'}
                      </h2>
                      <Badge tone={meta.tone}>{meta.label}</Badge>
                    </div>
                    <p className="text-xs text-ink-secondary truncate">{itemSummary}</p>
                    <p className="text-[11px] text-ink-muted tabular-nums">
                      {formatShortOrderId(order.orderId)} · {formatDateTime(order.createdAt)}
                    </p>
                  </div>
                </div>

                <div className="flex items-center justify-between sm:justify-end gap-4 shrink-0 pl-14 sm:pl-0">
                  <span className="text-sm font-bold text-ink tabular-nums">
                    {formatPrice(order.totalAmount)}
                  </span>
                  <ChevronRight className="h-4 w-4 text-ink-muted group-hover:text-accent transition-colors" />
                </div>
              </Link>
            )
          })}
        </div>
      )}
    </div>
  )
}
