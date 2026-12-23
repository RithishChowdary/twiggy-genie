import { Link } from 'react-router-dom'
import { Clock, Star } from 'lucide-react'
import type { RestaurantSearchResponse } from '../../api/types'
import { formatPrice, formatPriceBand } from '../../lib/format'
import { getCuisineImage, handleImageError } from '../../lib/images'
import { DietIndicator } from '../ui/Badge'

export function RestaurantCard({
  restaurant,
  imageVariant,
  imageSrc: providedImageSrc,
}: {
  restaurant: RestaurantSearchResponse
  imageVariant?: number
  imageSrc?: string
}) {
  const imageSrc = providedImageSrc
    || getCuisineImage(restaurant.cuisine, restaurant.id, imageVariant)
  const previewDishes = restaurant.matchingDishes.slice(0, 2)
  const extraCount = Math.max(0, restaurant.matchingDishes.length - previewDishes.length)

  return (
    <Link
      to={`/restaurants/${restaurant.id}`}
      className="group block rounded-2xl focus-visible:outline-2 focus-visible:outline-offset-4"
    >
      <div className="relative aspect-[16/10] w-full overflow-hidden rounded-xl bg-surface-muted card-shadow transition-shadow duration-200 group-hover:shadow-md">
        <img
          src={imageSrc}
          alt={`${restaurant.name} — ${restaurant.cuisine}`}
          loading="lazy"
          onError={handleImageError}
          className="h-full w-full object-cover transition-transform duration-300 ease-out group-hover:scale-[1.035]"
        />
        <div
          className="absolute inset-0 pointer-events-none"
          style={{ background: 'var(--image-scrim)' }}
        />

        {restaurant.estimatedDeliveryMinutes != null && (
          <span className="absolute bottom-2.5 left-2.5 inline-flex items-center gap-1 px-2 py-1 rounded-md bg-black/65 backdrop-blur-[2px] text-white text-[11px] font-semibold tabular-nums">
            <Clock className="h-3 w-3" />
            {restaurant.estimatedDeliveryMinutes} min
          </span>
        )}

        <span className="absolute bottom-2.5 right-2.5 px-2 py-1 rounded-md bg-black/65 backdrop-blur-[2px] text-white text-[11px] font-semibold tracking-wide">
          {formatPriceBand(restaurant.priceBand)}
        </span>
      </div>

      <div className="pt-3 space-y-1">
        <div className="flex items-start justify-between gap-2">
          <h3 className="font-display text-[15px] font-bold text-ink truncate group-hover:text-accent transition-colors">
            {restaurant.name}
          </h3>
          {restaurant.rating != null && (
            <span className="inline-flex items-center gap-1 px-1.5 py-0.5 rounded-md bg-veg-soft text-veg text-xs font-bold tabular-nums shrink-0">
              <Star className="h-3 w-3 fill-current" />
              {restaurant.rating.toFixed(1)}
            </span>
          )}
        </div>

        <p className="text-xs text-ink-secondary truncate">
          {restaurant.cuisine} · {restaurant.city}
          {!restaurant.open && (
            <span className="ml-1.5 text-danger font-semibold">· Closed</span>
          )}
        </p>

        {previewDishes.length > 0 && (
          <div className="pt-1.5 flex flex-wrap items-center gap-x-3 gap-y-1 text-xs text-ink-muted">
            {previewDishes.map((dish) => (
              <span key={dish.id} className="inline-flex items-center gap-1.5 min-w-0 max-w-full">
                <DietIndicator dishType={dish.dishType} />
                <span className="truncate">{dish.name}</span>
                <span className="tabular-nums font-medium text-ink-secondary shrink-0">
                  {formatPrice(dish.price)}
                </span>
              </span>
            ))}
            {extraCount > 0 && (
              <span className="text-[11px] font-medium text-accent shrink-0">
                +{extraCount} more
              </span>
            )}
          </div>
        )}
      </div>
    </Link>
  )
}
