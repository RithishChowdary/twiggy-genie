import type { DietPreference, OrderStatus } from '../api/types'

const inrFormatter = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  maximumFractionDigits: 0,
})

const inrDecimalFormatter = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
})

export function formatPrice(amount: number | null | undefined, currency = 'INR'): string {
  if (amount === null || amount === undefined || Number.isNaN(amount)) return '—'
  if (currency !== 'INR') {
    return `${currency} ${amount.toFixed(2)}`
  }
  return Number.isInteger(amount) ? inrFormatter.format(amount) : inrDecimalFormatter.format(amount)
}

export function formatPriceBand(band: number | null | undefined): string {
  if (!band || band <= 0) return '₹₹'
  return '₹'.repeat(Math.min(band, 4))
}

export function formatPriceBandLabel(band: number | null | undefined): string {
  switch (band) {
    case 1:
      return 'Budget'
    case 2:
      return 'Moderate'
    case 3:
      return 'Premium'
    default:
      return 'All'
  }
}

export function formatDiet(diet: DietPreference | string | undefined): string {
  switch ((diet || '').toUpperCase()) {
    case 'VEG':
      return 'Vegetarian'
    case 'NONVEG':
    case 'NON_VEG':
      return 'Non-veg'
    case 'JAIN':
      return 'Jain'
    case 'EGGETARIAN':
    case 'EGG':
      return 'Eggetarian'
    default:
      return diet || 'Standard'
  }
}

export function formatAllergen(allergen: string): string {
  return allergen
    .replace(/_/g, ' ')
    .replace(/\b\w/g, (char) => char.toUpperCase())
}

export function formatDateTime(iso: string | null | undefined): string {
  if (!iso) return '—'
  const date = new Date(iso)
  if (Number.isNaN(date.getTime())) return iso
  return new Intl.DateTimeFormat('en-IN', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
    hour: 'numeric',
    minute: '2-digit',
  }).format(date)
}

export function formatShortOrderId(orderId: string): string {
  if (!orderId) return ''
  return orderId.length > 10 ? `#${orderId.slice(0, 8).toUpperCase()}` : `#${orderId.toUpperCase()}`
}

export function getStatusMeta(status: OrderStatus): {
  label: string
  tone: 'info' | 'warning' | 'success' | 'danger' | 'neutral'
} {
  switch (status) {
    case 'PLACED':
      return { label: 'Order placed', tone: 'info' }
    case 'ACCEPTED':
      return { label: 'Accepted', tone: 'info' }
    case 'PREPARING':
      return { label: 'Preparing', tone: 'warning' }
    case 'OUT_FOR_DELIVERY':
      return { label: 'Out for delivery', tone: 'warning' }
    case 'DELIVERED':
      return { label: 'Delivered', tone: 'success' }
    case 'CANCELLED':
      return { label: 'Cancelled', tone: 'danger' }
    default:
      return { label: status, tone: 'neutral' }
  }
}
