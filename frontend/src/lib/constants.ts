import type { OrderStatus } from '../api/types'

export const CITIES = [
  'Bengaluru',
  'Chennai',
  'Delhi',
  'Hyderabad',
  'Mumbai',
  'Pune',
] as const

export const CUISINES = [
  'South Indian',
  'North Indian',
  'Biryani',
  'Chinese',
  'Street Food',
  'Healthy',
  'Seafood',
  'Desserts',
] as const

export const ALLERGENS = [
  { value: 'dairy', label: 'Dairy' },
  { value: 'egg', label: 'Egg' },
  { value: 'gluten', label: 'Gluten' },
  { value: 'peanut', label: 'Peanut' },
  { value: 'shellfish', label: 'Shellfish' },
  { value: 'soy', label: 'Soy' },
  { value: 'tree_nut', label: 'Tree nut' },
] as const

export const DIET_OPTIONS = [
  { value: 'veg', label: 'Vegetarian', description: 'Plant-based & dairy' },
  { value: 'jain', label: 'Jain', description: 'No meat, egg, or root veg' },
  { value: 'eggetarian', label: 'Eggetarian', description: 'Vegetarian plus egg' },
  { value: 'nonveg', label: 'Non-veg', description: 'No meat restrictions' },
] as const

export const CANCELLABLE_STATUSES: ReadonlySet<OrderStatus> = new Set([
  'PLACED',
  'ACCEPTED',
  'PREPARING',
])

export const ORDER_TIMELINE_STEPS: { status: OrderStatus; label: string; description: string }[] = [
  { status: 'PLACED', label: 'Placed', description: 'Order received' },
  { status: 'ACCEPTED', label: 'Accepted', description: 'Confirmed by kitchen' },
  { status: 'PREPARING', label: 'Preparing', description: 'Freshly cooking' },
  { status: 'OUT_FOR_DELIVERY', label: 'On the way', description: 'Out for delivery' },
  { status: 'DELIVERED', label: 'Delivered', description: 'Enjoy your meal' },
]

export const TOOL_ACTIVITY_LABELS: Record<string, string> = {
  search_restaurants: 'Searched restaurants',
  get_menu: 'Checked restaurant menu',
  add_to_cart: 'Updated your cart',
  view_cart: 'Viewed your cart',
  preview_order: 'Prepared order preview',
  place_order: 'Placed your order',
  track_order: 'Checked order status',
  cancel_order: 'Cancelled order',
}

export const CART_MUTATING_TOOLS = new Set([
  'add_to_cart',
  'place_order',
  'clear_cart',
])

export const GENIE_PROMPTS = [
  'Show me top-rated spots open right now under ₹400',
  'Find vegetarian dishes I can eat that arrive under 35 minutes',
  'What is currently in my cart?',
  'Check the status of my latest order',
]
