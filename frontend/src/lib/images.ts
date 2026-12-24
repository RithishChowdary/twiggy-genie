import type { SyntheticEvent } from 'react'

const CUISINE_IMAGE_POOLS: Record<string, readonly string[]> = {
  'south indian': ['/images/south-indian.jpg', '/images/hero-spread.jpg', '/images/healthy.jpg'],
  'north indian': ['/images/north-indian.jpg', '/images/hero-spread.jpg', '/images/healthy.jpg'],
  biryani: ['/images/hero-spread.jpg', '/images/north-indian.jpg', '/images/chinese.jpg'],
  chinese: ['/images/chinese.jpg', '/images/healthy.jpg', '/images/hero-spread.jpg'],
  'street food': ['/images/street-food.jpg', '/images/south-indian.jpg', '/images/hero-spread.jpg'],
  healthy: ['/images/healthy.jpg', '/images/south-indian.jpg', '/images/chinese.jpg'],
  seafood: ['/images/north-indian.jpg', '/images/chinese.jpg', '/images/hero-spread.jpg'],
  desserts: ['/images/street-food.jpg', '/images/hero-spread.jpg', '/images/healthy.jpg'],
}

const RESTAURANT_IMAGE_POOLS: Record<string, readonly string[]> = {
  'south indian': [
    '/images/restaurants/dosa-house.jpg',
    '/images/restaurants/south-indian-kitchen.jpg',
  ],
  chinese: ['/images/restaurants/chinese-wok.jpg'],
  biryani: [
    '/images/restaurants/biryani-express.jpg',
    '/images/restaurants/hyderabad-house.jpg',
  ],
  'street food': [
    '/images/restaurants/mumbai-street-food.jpg',
    '/images/restaurants/chaat-hub.jpg',
  ],
  healthy: ['/images/restaurants/green-bowl.jpg'],
  desserts: ['/images/restaurants/dessert-studio.jpg'],
  'north indian': [
    '/images/restaurants/punjabi-dhaba.jpg',
    '/images/restaurants/tandoori-nights.jpg',
    '/images/restaurants/spice-garden.jpg',
    '/images/restaurants/royal-thali.jpg',
    '/images/restaurants/curry-culture.jpg',
  ],
  seafood: ['/images/restaurants/coastal-kitchen.jpg'],
}

const CUISINE_CATEGORY_IMAGES: Record<string, string> = {
  desserts: '/images/Desserts.jpg',
  seafood: '/images/seafood.jpg',
}

const RESTAURANT_FALLBACK_IMAGE = '/images/restaurants/dosa-house.jpg'

export const HERO_SPREAD_IMAGE = '/images/hero-spread.jpg'

export function getRestaurantImage(
  restaurant: { id?: string | null; name?: string | null; cuisine?: string | null } | null | undefined,
): string {
  const name = (restaurant?.name || '').trim().toLowerCase()

  if (/\b(dosa|tiffin|south indian)\b/.test(name)) {
    return '/images/restaurants/dosa-house.jpg'
  }
  if (/\b(sweet|dessert|desi cafe)\b/.test(name)) {
    return '/images/restaurants/dessert-studio.jpg'
  }
  if (/\b(dragon|chinese|wok)\b/.test(name)) {
    return '/images/restaurants/chinese-wok.jpg'
  }
  if (/\bchaat\b/.test(name)) {
    return '/images/restaurants/chaat-hub.jpg'
  }
  if (/\b(coastal|seafood)\b/.test(name)) {
    return '/images/restaurants/coastal-kitchen.jpg'
  }
  if (/\b(biryani|hyderabad)\b/.test(name)) {
    return '/images/restaurants/biryani-express.jpg'
  }
  if (/\broyal\b/.test(name)) {
    return '/images/restaurants/royal-thali.jpg'
  }
  if (/\bspice\b/.test(name)) {
    return '/images/restaurants/spice-garden.jpg'
  }
  if (/\b(grill|tandoori)\b/.test(name)) {
    return '/images/restaurants/tandoori-nights.jpg'
  }
  if (/\bgreen\b/.test(name)) {
    return '/images/restaurants/green-bowl.jpg'
  }
  if (/\bcurry\b/.test(name)) {
    return '/images/restaurants/curry-culture.jpg'
  }
  if (/\b(mumbai|street food)\b/.test(name)) {
    return '/images/restaurants/mumbai-street-food.jpg'
  }
  if (/\bpunjabi\b/.test(name)) {
    return '/images/restaurants/punjabi-dhaba.jpg'
  }

  const key = (restaurant?.cuisine || '').trim().toLowerCase()
  const pool = RESTAURANT_IMAGE_POOLS[key]
  if (!pool?.length) return RESTAURANT_FALLBACK_IMAGE

  const seed = (restaurant?.id || '').trim()
  if (!seed || pool.length === 1) return pool[0]

  let hash = 2166136261
  for (let index = 0; index < seed.length; index += 1) {
    hash ^= seed.charCodeAt(index)
    hash = Math.imul(hash, 16777619)
  }
  return pool[(hash >>> 0) % pool.length]
}

export function getCuisineCategoryImage(cuisine: string | null | undefined): string {
  const key = (cuisine || '').trim().toLowerCase()
  return CUISINE_CATEGORY_IMAGES[key] || getCuisineImage(cuisine)
}

export function handleRestaurantImageError(
  event: SyntheticEvent<HTMLImageElement>,
) {
  handleImageError(event, RESTAURANT_FALLBACK_IMAGE)
}

export function getCuisineImage(
  cuisine: string | null | undefined,
  restaurantId?: string | null,
  imageVariant?: number,
): string {
  const key = (cuisine || '').trim().toLowerCase()
  const pool = CUISINE_IMAGE_POOLS[key] || [HERO_SPREAD_IMAGE]
  if (pool.length === 1) return pool[0]

  const seed = (restaurantId || '').trim()
  if (!seed) return pool[0]

  let hash = 2166136261
  for (let index = 0; index < seed.length; index += 1) {
    hash ^= seed.charCodeAt(index)
    hash = Math.imul(hash, 16777619)
  }
  const baseIndex = (hash >>> 0) % pool.length
  const variantIndex = imageVariant == null ? 0 : imageVariant
  return pool[(baseIndex + variantIndex) % pool.length]
}

export function handleImageError(
  event: SyntheticEvent<HTMLImageElement>,
  fallback = HERO_SPREAD_IMAGE,
) {
  const image = event.currentTarget
  if (image.src.endsWith(fallback)) {
    image.style.opacity = '0'
    return
  }
  image.src = fallback
}
