import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import {
  ArrowLeft,
  ArrowRight,
  Clock,
  Info,
  MapPin,
  Search,
  ShoppingBag,
  Star,
} from 'lucide-react'
import { restaurantApi } from '../api/services'
import type { RestaurantMenuResponse } from '../api/types'
import { useCart } from '../context/CartContext'
import { formatPrice, formatPriceBand } from '../lib/format'
import { getRestaurantImage, handleRestaurantImageError } from '../lib/images'
import { DishRow } from '../components/restaurant/DishRow'
import { Badge } from '../components/ui/Badge'
import { Button } from '../components/ui/Button'
import { EmptyState, ErrorBanner } from '../components/ui/Feedback'

type MenuTab = 'all' | 'compatible' | 'veg' | 'jain'

export function RestaurantMenuPage() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const { cart, mutating, addItem, updateQuantity, getItemByDishId, setDrawerOpen } = useCart()

  const [menu, setMenu] = useState<RestaurantMenuResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [tab, setTab] = useState<MenuTab>('all')
  const [query, setQuery] = useState('')

  const loadMenu = useCallback(async () => {
    if (!id) return
    setLoading(true)
    setError(null)
    try {
      const data = await restaurantApi.menu(id)
      setMenu(data)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load menu.')
    } finally {
      setLoading(false)
    }
  }, [id])

  useEffect(() => {
    void loadMenu()
  }, [loadMenu])

  const filteredDishes = useMemo(() => {
    if (!menu) return []
    const q = query.trim().toLowerCase()
    return menu.dishes.filter((dish) => {
      if (tab === 'compatible' && !dish.compatible) return false
      if (tab === 'veg' && dish.dishType !== 'VEG') return false
      if (tab === 'jain' && !dish.jainFriendly) return false
      if (q && !dish.name.toLowerCase().includes(q)) return false
      return true
    })
  }, [menu, tab, query])

  const compatibleCount = useMemo(
    () => (menu ? menu.dishes.filter((d) => d.compatible).length : 0),
    [menu]
  )

  const differentRestaurantInCart = Boolean(
    cart?.restaurant && menu && cart.restaurant.id !== menu.id && (cart.itemCount ?? 0) > 0
  )

  if (loading) {
    return (
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 pt-6 space-y-6">
        <div className="h-52 sm:h-64 rounded-2xl skeleton" />
        <div className="h-8 w-1/3 rounded skeleton" />
        <div className="space-y-4">
          {Array.from({ length: 5 }).map((_, i) => (
            <div key={i} className="h-20 rounded-xl skeleton" />
          ))}
        </div>
      </div>
    )
  }

  if (error || !menu) {
    return (
      <div className="max-w-3xl mx-auto px-4 sm:px-6 lg:px-8 pt-10 space-y-4">
        <Link
          to="/"
          className="inline-flex items-center gap-1.5 text-sm font-medium text-ink-secondary hover:text-ink"
        >
          <ArrowLeft className="h-4 w-4" />
          Back to restaurants
        </Link>
        <ErrorBanner
          message={error || 'Restaurant not found.'}
          onRetry={() => void loadMenu()}
        />
      </div>
    )
  }

  const tabs: { key: MenuTab; label: string; count?: number }[] = [
    { key: 'all', label: 'All dishes', count: menu.dishes.length },
    { key: 'compatible', label: 'Compatible', count: compatibleCount },
    { key: 'veg', label: 'Veg only' },
    { key: 'jain', label: 'Jain-friendly' },
  ]

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 pt-5 pb-10 space-y-6">
      <Link
        to="/"
        className="inline-flex items-center gap-1.5 text-xs font-semibold text-ink-secondary hover:text-ink transition-colors"
      >
        <ArrowLeft className="h-3.5 w-3.5" />
        All restaurants
      </Link>

      {/* Editorial banner header */}
      <section className="relative h-52 sm:h-64 rounded-2xl overflow-hidden bg-surface-muted card-shadow">
        <img
          src={getRestaurantImage(menu)}
          alt={`${menu.name} — ${menu.cuisine}`}
          onError={handleRestaurantImageError}
          className="w-full h-full object-cover"
        />
        <div
          className="absolute inset-0"
          style={{
            background:
              'linear-gradient(to top, rgba(16, 14, 12, 0.9) 0%, rgba(16, 14, 12, 0.45) 55%, rgba(16, 14, 12, 0.12) 100%)',
          }}
        />
        <div className="absolute inset-x-0 bottom-0 p-5 sm:p-7 text-white flex flex-col sm:flex-row sm:items-end justify-between gap-4">
          <div className="space-y-1.5">
            <div className="flex flex-wrap items-center gap-2">
              <span
                className={`inline-flex items-center px-2 py-0.5 rounded-md text-[11px] font-bold ${
                  menu.open
                    ? 'bg-veg text-white'
                    : 'bg-danger text-white'
                }`}
              >
                {menu.open ? 'Open now' : 'Closed'}
              </span>
              <span className="text-xs font-medium text-white/85">
                {menu.cuisine} · {formatPriceBand(menu.priceBand)}
              </span>
            </div>
            <h1 className="font-display text-2xl sm:text-3xl font-extrabold tracking-tight">
              {menu.name}
            </h1>
            <div className="flex flex-wrap items-center gap-x-4 gap-y-1 text-xs text-white/85">
              <span className="inline-flex items-center gap-1">
                <MapPin className="h-3.5 w-3.5" />
                {menu.city}
              </span>
              {menu.openHours && (
                <span className="inline-flex items-center gap-1 tabular-nums">
                  <Clock className="h-3.5 w-3.5" />
                  {menu.openHours}
                </span>
              )}
            </div>
          </div>

          {menu.rating != null && (
            <div className="inline-flex items-center gap-1.5 self-start sm:self-end px-3 py-1.5 rounded-xl bg-white/15 backdrop-blur-sm border border-white/20 text-white">
              <Star className="h-4 w-4 fill-[#fbbf24] text-[#fbbf24]" />
              <span className="text-base font-bold tabular-nums">{menu.rating.toFixed(1)}</span>
            </div>
          )}
        </div>
      </section>

      {!menu.canAcceptOrders && (
        <div className="flex items-start gap-2.5 rounded-xl bg-warning-soft border border-warning/25 px-4 py-3 text-sm text-ink-secondary">
          <Info className="h-4 w-4 text-warning shrink-0 mt-0.5" />
          <span>This restaurant is not accepting orders right now. You can still browse its menu.</span>
        </div>
      )}

      {differentRestaurantInCart && cart?.restaurant && (
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 rounded-xl bg-info-soft border border-info/25 px-4 py-3 text-xs text-ink-secondary">
          <span>
            Your cart currently holds items from{' '}
            <strong className="text-ink">{cart.restaurant.name}</strong>. One cart can contain
            items from a single restaurant at a time.
          </span>
          <Button variant="outline" size="sm" onClick={() => setDrawerOpen(true)}>
            View cart
          </Button>
        </div>
      )}

      {/* Menu content + slim sticky cart summary rail */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
        <div className="lg:col-span-8 space-y-4">
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 pb-3 border-b border-border">
            <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar">
              {tabs.map((item) => {
                const active = tab === item.key
                return (
                  <button
                    key={item.key}
                    type="button"
                    onClick={() => setTab(item.key)}
                    className={`px-3 py-1.5 rounded-lg text-xs font-semibold whitespace-nowrap transition-colors ${
                      active
                        ? 'bg-accent-soft text-accent'
                        : 'text-ink-secondary hover:text-ink hover:bg-surface-muted'
                    }`}
                  >
                    {item.label}
                    {item.count !== undefined && (
                      <span className="ml-1 opacity-75 tabular-nums">({item.count})</span>
                    )}
                  </button>
                )
              })}
            </div>

            <div className="relative sm:w-56">
              <Search className="h-3.5 w-3.5 text-ink-muted absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none" />
              <input
                type="search"
                placeholder="Search this menu..."
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                className="w-full h-9 pl-8 pr-3 rounded-lg bg-surface text-ink placeholder:text-ink-muted text-xs border border-border focus:outline-none focus:border-accent"
              />
            </div>
          </div>

          {filteredDishes.length === 0 ? (
            <EmptyState
              icon={<Search className="h-5 w-5" />}
              title="No dishes match this filter"
              description="Try switching back to All dishes or clearing your search query."
              action={
                <Button
                  variant="secondary"
                  size="sm"
                  onClick={() => {
                    setTab('all')
                    setQuery('')
                  }}
                >
                  Show all dishes
                </Button>
              }
            />
          ) : (
            <div>
              {filteredDishes.map((dish) => {
                const cartItem = getItemByDishId(dish.id)
                const canAdd = menu.canAcceptOrders && dish.compatible
                const disabledReason = !menu.canAcceptOrders
                  ? 'Restaurant closed'
                  : !dish.compatible
                  ? 'Diet / allergen conflict'
                  : undefined

                return (
                  <DishRow
                    key={dish.id}
                    dish={dish}
                    quantity={cartItem?.quantity ?? 0}
                    canAdd={canAdd}
                    disabledReason={disabledReason}
                    mutating={mutating}
                    onAdd={() => void addItem(dish.id, 1, dish.name)}
                    onIncrease={() => {
                      if (cartItem) {
                        void updateQuantity(cartItem.id, cartItem.quantity + 1)
                      } else {
                        void addItem(dish.id, 1, dish.name)
                      }
                    }}
                    onDecrease={() => {
                      if (cartItem) {
                        void updateQuantity(cartItem.id, cartItem.quantity - 1)
                      }
                    }}
                  />
                )
              })}
            </div>
          )}
        </div>

        {/* Sticky cart sidebar on desktop */}
        <aside className="hidden lg:block lg:col-span-4 sticky top-24">
          <div className="rounded-2xl bg-surface border border-border card-shadow p-5 space-y-4">
            <div className="flex items-center justify-between">
              <h2 className="font-display text-base font-bold text-ink flex items-center gap-2">
                <ShoppingBag className="h-4 w-4 text-accent" />
                Order summary
              </h2>
              {cart && cart.itemCount > 0 && (
                <Badge tone="accent">{cart.itemCount} items</Badge>
              )}
            </div>

            {!cart || cart.items.length === 0 ? (
              <p className="text-xs text-ink-muted leading-relaxed py-4 border-t border-border">
                Your cart is empty. Add compatible dishes from this menu to begin your order.
              </p>
            ) : (
              <>
                {cart.restaurant && (
                  <p className="text-xs font-medium text-ink-secondary border-t border-border pt-3">
                    From <span className="text-ink font-semibold">{cart.restaurant.name}</span>
                  </p>
                )}
                <ul className="divide-y divide-border/70 max-h-60 overflow-y-auto pr-1">
                  {cart.items.map((item) => (
                    <li key={item.id} className="py-2.5 flex items-center justify-between gap-2 text-xs">
                      <span className="text-ink font-medium truncate">
                        {item.quantity}× {item.name}
                      </span>
                      <span className="tabular-nums text-ink-secondary font-semibold shrink-0">
                        {formatPrice(item.subtotal)}
                      </span>
                    </li>
                  ))}
                </ul>
                <div className="border-t border-border pt-3 flex items-center justify-between text-sm">
                  <span className="text-ink-secondary">Subtotal</span>
                  <span className="font-bold text-ink tabular-nums">
                    {formatPrice(cart.totalAmount)}
                  </span>
                </div>
                <Button
                  variant="primary"
                  size="lg"
                  className="w-full"
                  onClick={() => navigate('/cart')}
                >
                  Review &amp; checkout
                  <ArrowRight className="h-4 w-4" />
                </Button>
              </>
            )}
          </div>
        </aside>
      </div>
    </div>
  )
}
