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

export const HERO_SPREAD_IMAGE = '/images/hero-spread.jpg'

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
