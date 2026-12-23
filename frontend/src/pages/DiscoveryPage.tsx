import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  MapPin,
  MessageSquareText,
  RotateCcw,
  Search,
  SlidersHorizontal,
  UtensilsCrossed,
} from 'lucide-react'
import { restaurantApi } from '../api/services'
import type { RestaurantSearchResponse } from '../api/types'
import { useAuth } from '../context/AuthContext'
import { CITIES, CUISINES } from '../lib/constants'
import { formatDiet } from '../lib/format'
import { getCuisineImage } from '../lib/images'
import { RestaurantCard } from '../components/restaurant/RestaurantCard'
import { Button } from '../components/ui/Button'
import { EmptyState, ErrorBanner, RestaurantGridSkeleton } from '../components/ui/Feedback'

type SortKey = 'recommended' | 'rating' | 'eta'

export function DiscoveryPage() {
  const { user } = useAuth()

  const [city, setCity] = useState<string>(user?.city || CITIES[0])
  const [cuisine, setCuisine] = useState<string>('')
  const [minRating, setMinRating] = useState<string>('')
  const [maxPriceBand, setMaxPriceBand] = useState<string>('')
  const [maxDishPrice, setMaxDishPrice] = useState<string>('')
  const [maxDeliveryMinutes, setMaxDeliveryMinutes] = useState<string>('')
  const [vegOnly, setVegOnly] = useState(false)
  const [sortBy, setSortBy] = useState<SortKey>('recommended')
  const [searchText, setSearchText] = useState('')
  const [showAdvanced, setShowAdvanced] = useState(false)

  const [restaurants, setRestaurants] = useState<RestaurantSearchResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    if (user?.city) {
      setCity(user.city)
    }
  }, [user?.city])

  const fetchRestaurants = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const results = await restaurantApi.search({
        city,
        cuisine: cuisine || undefined,
        minRating: minRating ? Number(minRating) : undefined,
        maxPriceBand: maxPriceBand ? Number(maxPriceBand) : undefined,
        maxDishPrice: maxDishPrice ? Number(maxDishPrice) : undefined,
        vegOnly: vegOnly || undefined,
        maxDeliveryMinutes: maxDeliveryMinutes ? Number(maxDeliveryMinutes) : undefined,
      })
      setRestaurants(results)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load restaurants.')
    } finally {
      setLoading(false)
    }
  }, [city, cuisine, minRating, maxPriceBand, maxDishPrice, vegOnly, maxDeliveryMinutes])

  useEffect(() => {
    const timer = window.setTimeout(() => {
      void fetchRestaurants()
    }, 150)
    return () => window.clearTimeout(timer)
  }, [fetchRestaurants])

  const activeFilterCount =
    (cuisine ? 1 : 0) +
    (minRating ? 1 : 0) +
    (maxPriceBand ? 1 : 0) +
    (maxDishPrice ? 1 : 0) +
    (maxDeliveryMinutes ? 1 : 0) +
    (vegOnly ? 1 : 0)

  const clearFilters = () => {
    setCuisine('')
    setMinRating('')
    setMaxPriceBand('')
    setMaxDishPrice('')
    setMaxDeliveryMinutes('')
    setVegOnly(false)
    setSearchText('')
  }

  const displayedRestaurants = useMemo(() => {
    const q = searchText.trim().toLowerCase()
    const filtered = q
      ? restaurants.filter(
          (r) =>
            r.name.toLowerCase().includes(q) ||
            r.cuisine.toLowerCase().includes(q) ||
            r.matchingDishes.some((d) => d.name.toLowerCase().includes(q))
        )
      : restaurants

    const copy = [...filtered]
    if (sortBy === 'rating') {
      copy.sort((a, b) => (b.rating ?? 0) - (a.rating ?? 0))
    } else if (sortBy === 'eta') {
      copy.sort(
        (a, b) => (a.estimatedDeliveryMinutes ?? 999) - (b.estimatedDeliveryMinutes ?? 999)
      )
    }
    return copy
  }, [restaurants, searchText, sortBy])

  let previousDiscoveryImage: string | null = null
  const discoveryCards = displayedRestaurants.map((restaurant, index) => {
    let imageSrc = getCuisineImage(restaurant.cuisine, restaurant.id, index)
    if (imageSrc === previousDiscoveryImage) {
      for (let variant = 0; variant < 6; variant += 1) {
        const candidate = getCuisineImage(restaurant.cuisine, restaurant.id, variant)
        if (candidate !== previousDiscoveryImage) {
          imageSrc = candidate
          break
        }
      }
    }
    previousDiscoveryImage = imageSrc
    return { restaurant, imageSrc }
  })

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 pt-6 pb-8 space-y-8">
      {/* Compact editorial masthead with live search and city */}
      <section className="flex flex-col lg:flex-row lg:items-end justify-between gap-5">
        <div className="max-w-2xl">
          <div className="inline-flex items-center gap-1.5 text-xs font-semibold text-accent mb-2">
            <MapPin className="h-3.5 w-3.5" />
            <span>Delivering in {city}</span>
            {user && (
              <>
                <span className="text-border-strong">·</span>
                <span className="text-ink-secondary font-medium">
                  Filtered for {formatDiet(user.diet)}
                </span>
              </>
            )}
          </div>
          <h1 className="font-display text-2xl sm:text-3xl font-extrabold text-ink tracking-tight">
            What are you in the mood for?
          </h1>
          <p className="mt-1.5 text-sm text-ink-secondary">
            Every restaurant below has open hours and dishes verified against your dietary profile.
          </p>
        </div>

        <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-2.5 w-full lg:w-auto">
          <div className="relative flex-1 sm:w-72">
            <Search className="h-4 w-4 text-ink-muted absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none" />
            <input
              type="search"
              placeholder="Search restaurants or dishes..."
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
              className="w-full h-10 pl-9 pr-3 rounded-lg bg-surface text-ink placeholder:text-ink-muted text-sm border border-border hover:border-border-strong focus:outline-none focus:ring-2 focus:ring-accent/25 focus:border-accent"
            />
          </div>
          <select
            aria-label="Select city"
            value={city}
            onChange={(e) => setCity(e.target.value)}
            className="h-10 px-3 rounded-lg bg-surface text-ink text-sm font-medium border border-border hover:border-border-strong focus:outline-none focus:ring-2 focus:ring-accent/25 focus:border-accent"
          >
            {CITIES.map((c) => (
              <option key={c} value={c}>
                {c}
              </option>
            ))}
          </select>
        </div>
      </section>

      {/* Cuisine discovery strip with real photography */}
      <section aria-label="Browse by cuisine">
        <div className="flex items-center justify-between mb-3">
          <h2 className="font-display text-base font-bold text-ink">Browse by cuisine</h2>
          {cuisine && (
            <button
              type="button"
              onClick={() => setCuisine('')}
              className="text-xs font-semibold text-accent hover:text-accent-hover"
            >
              Show all cuisines
            </button>
          )}
        </div>
        <div className="flex gap-4 overflow-x-auto no-scrollbar pb-1 -mx-4 px-4 sm:mx-0 sm:px-0">
          {CUISINES.map((item) => {
            const active = cuisine === item
            return (
              <button
                key={item}
                type="button"
                onClick={() => setCuisine(active ? '' : item)}
                className="group flex flex-col items-center gap-2 shrink-0 w-[86px] focus-visible:outline-2 focus-visible:outline-offset-2 rounded-xl"
              >
                <span
                  className={`relative block w-16 h-16 sm:w-[72px] sm:h-[72px] rounded-full overflow-hidden border-2 transition-all duration-150 ${
                    active
                      ? 'border-accent ring-2 ring-accent/25'
                      : 'border-transparent group-hover:border-border-strong'
                  }`}
                >
                  <img
                    src={getCuisineImage(item)}
                    alt={item}
                    className="w-full h-full object-cover transition-transform duration-200 group-hover:scale-105"
                  />
                </span>
                <span
                  className={`text-xs text-center leading-tight transition-colors ${
                    active ? 'font-bold text-accent' : 'font-medium text-ink-secondary group-hover:text-ink'
                  }`}
                >
                  {item}
                </span>
              </button>
            )
          })}
        </div>
      </section>

      {/* Flat hairline filter bar */}
      <section className="border-y border-border py-3 space-y-3">
        <div className="flex flex-wrap items-center justify-between gap-2.5">
          <div className="flex flex-wrap items-center gap-2">
            <button
              type="button"
              onClick={() => setShowAdvanced((prev) => !prev)}
              className={`inline-flex items-center gap-1.5 h-8 px-3 rounded-full text-xs font-semibold border transition-colors ${
                showAdvanced || activeFilterCount > 0
                  ? 'bg-accent-soft border-accent/30 text-accent'
                  : 'bg-surface border-border text-ink-secondary hover:border-border-strong hover:text-ink'
              }`}
            >
              <SlidersHorizontal className="h-3.5 w-3.5" />
              Filters{activeFilterCount > 0 ? ` (${activeFilterCount})` : ''}
            </button>

            <button
              type="button"
              onClick={() => setVegOnly((prev) => !prev)}
              className={`h-8 px-3 rounded-full text-xs font-semibold border transition-colors ${
                vegOnly
                  ? 'bg-veg-soft border-veg/35 text-veg'
                  : 'bg-surface border-border text-ink-secondary hover:border-border-strong'
              }`}
            >
              Veg only
            </button>

            <button
              type="button"
              onClick={() => setMinRating(minRating === '4.5' ? '' : '4.5')}
              className={`h-8 px-3 rounded-full text-xs font-semibold border transition-colors ${
                minRating === '4.5'
                  ? 'bg-ink text-bg border-transparent'
                  : 'bg-surface border-border text-ink-secondary hover:border-border-strong'
              }`}
            >
              Rating 4.5+
            </button>

            <button
              type="button"
              onClick={() => setMaxPriceBand(maxPriceBand === '1' ? '' : '1')}
              className={`h-8 px-3 rounded-full text-xs font-semibold border transition-colors ${
                maxPriceBand === '1'
                  ? 'bg-ink text-bg border-transparent'
                  : 'bg-surface border-border text-ink-secondary hover:border-border-strong'
              }`}
            >
              Budget (₹)
            </button>

            <button
              type="button"
              onClick={() => setMaxDeliveryMinutes(maxDeliveryMinutes === '35' ? '' : '35')}
              className={`h-8 px-3 rounded-full text-xs font-semibold border transition-colors ${
                maxDeliveryMinutes === '35'
                  ? 'bg-ink text-bg border-transparent'
                  : 'bg-surface border-border text-ink-secondary hover:border-border-strong'
              }`}
            >
              Under 35 min
            </button>

            {activeFilterCount > 0 && (
              <button
                type="button"
                onClick={clearFilters}
                className="inline-flex items-center gap-1 h-8 px-2.5 text-xs font-medium text-ink-muted hover:text-ink"
              >
                <RotateCcw className="h-3 w-3" />
                Reset
              </button>
            )}
          </div>

          <div className="flex items-center gap-2 ml-auto">
            <label htmlFor="sort-select" className="text-xs text-ink-muted hidden sm:inline">
              Sort
            </label>
            <select
              id="sort-select"
              value={sortBy}
              onChange={(e) => setSortBy(e.target.value as SortKey)}
              className="h-8 px-2.5 rounded-lg bg-surface text-ink text-xs font-medium border border-border hover:border-border-strong focus:outline-none focus:border-accent"
            >
              <option value="recommended">Recommended</option>
              <option value="rating">Highest rated</option>
              <option value="eta">Fastest delivery</option>
            </select>
          </div>
        </div>

        {showAdvanced && (
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3 pt-2 border-t border-border/60 animate-fade-in">
            <div>
              <label className="block text-[11px] font-semibold text-ink-muted mb-1">
                Minimum rating
              </label>
              <select
                value={minRating}
                onChange={(e) => setMinRating(e.target.value)}
                className="w-full h-9 px-2.5 rounded-lg bg-surface text-ink text-xs border border-border focus:outline-none focus:border-accent"
              >
                <option value="">Any rating</option>
                <option value="3.5">3.5 &amp; above</option>
                <option value="4.0">4.0 &amp; above</option>
                <option value="4.5">4.5 &amp; above</option>
              </select>
            </div>
            <div>
              <label className="block text-[11px] font-semibold text-ink-muted mb-1">
                Price band
              </label>
              <select
                value={maxPriceBand}
                onChange={(e) => setMaxPriceBand(e.target.value)}
                className="w-full h-9 px-2.5 rounded-lg bg-surface text-ink text-xs border border-border focus:outline-none focus:border-accent"
              >
                <option value="">All budgets</option>
                <option value="1">₹ — Budget</option>
                <option value="2">₹₹ — Moderate</option>
                <option value="3">₹₹₹ — Premium</option>
              </select>
            </div>
            <div>
              <label className="block text-[11px] font-semibold text-ink-muted mb-1">
                Max dish price (INR)
              </label>
              <input
                type="number"
                min={50}
                step={50}
                placeholder="e.g. 300"
                value={maxDishPrice}
                onChange={(e) => setMaxDishPrice(e.target.value)}
                className="w-full h-9 px-2.5 rounded-lg bg-surface text-ink text-xs border border-border placeholder:text-ink-muted focus:outline-none focus:border-accent"
              />
            </div>
            <div>
              <label className="block text-[11px] font-semibold text-ink-muted mb-1">
                Max delivery time (min)
              </label>
              <input
                type="number"
                min={15}
                max={120}
                step={5}
                placeholder="e.g. 40"
                value={maxDeliveryMinutes}
                onChange={(e) => setMaxDeliveryMinutes(e.target.value)}
                className="w-full h-9 px-2.5 rounded-lg bg-surface text-ink text-xs border border-border placeholder:text-ink-muted focus:outline-none focus:border-accent"
              />
            </div>
          </div>
        )}
      </section>

      {/* Results */}
      <section aria-live="polite" className="space-y-4">
        <div className="flex items-center justify-between gap-4">
          <h2 className="font-display text-lg font-bold text-ink">
            {loading
              ? `Finding kitchens in ${city}...`
              : `${displayedRestaurants.length} ${
                  displayedRestaurants.length === 1 ? 'restaurant' : 'restaurants'
                } in ${city}`}
          </h2>
          <Link
            to="/genie"
            className="hidden sm:inline-flex items-center gap-1.5 text-xs font-semibold text-accent hover:text-accent-hover transition-colors"
          >
            <MessageSquareText className="h-3.5 w-3.5" />
            Not sure? Ask Genie
          </Link>
        </div>

        {error && <ErrorBanner message={error} onRetry={() => void fetchRestaurants()} />}

        {loading ? (
          <RestaurantGridSkeleton count={6} />
        ) : displayedRestaurants.length === 0 ? (
          <EmptyState
            icon={<UtensilsCrossed className="h-5 w-5" />}
            title="No matching restaurants found"
            description="Try loosening a filter, switching cities, or clearing your search query to see more open kitchens."
            action={
              <Button variant="secondary" size="sm" onClick={clearFilters}>
                Clear all filters
              </Button>
            }
          />
        ) : (
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-x-6 gap-y-9">
            {discoveryCards.map(({ restaurant, imageSrc }) => {
              return (
                <RestaurantCard
                  key={restaurant.id}
                  restaurant={restaurant}
                  imageSrc={imageSrc}
                />
              )
            })}
          </div>
        )}
      </section>
    </div>
  )
}
