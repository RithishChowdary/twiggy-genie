export type DietPreference = 'VEG' | 'NONVEG' | 'JAIN' | 'EGGETARIAN'
export type DishType = 'VEG' | 'EGG' | 'NON_VEG'
export type OrderStatus =
  | 'PLACED'
  | 'ACCEPTED'
  | 'PREPARING'
  | 'OUT_FOR_DELIVERY'
  | 'DELIVERED'
  | 'CANCELLED'

export interface TokenResponse {
  token: string
}

export interface RegisterRequest {
  email: string
  password: string
  city: string
  address: string
  diet: 'veg' | 'nonveg' | 'jain' | 'eggetarian'
  allergens: string[]
  defaultBudget: number
}

export interface LoginRequest {
  email: string
  password: string
}

export interface UserMeResponse {
  userId: number
  email: string
  city: string
  diet: DietPreference
  defaultBudget: number
  allergens: string[]
}

export interface DishSummary {
  id: string
  name: string
  dishType: DishType
  price: number
  preparationMinutes: number
}

export interface RestaurantSearchResponse {
  id: string
  name: string
  city: string
  cuisine: string
  rating: number | null
  priceBand: number | null
  open: boolean
  estimatedDeliveryMinutes: number | null
  matchingDishes: DishSummary[]
}

export interface RestaurantSearchParams {
  city?: string
  cuisine?: string
  minRating?: number
  maxPriceBand?: number
  maxDishPrice?: number
  vegOnly?: boolean
  maxDeliveryMinutes?: number
}

export interface MenuDish {
  id: string
  name: string
  dishType: DishType
  price: number
  rating: number | null
  spiceLevel: number | null
  preparationMinutes: number | null
  allergens: string[]
  jainFriendly: boolean
  compatible: boolean
}

export interface RestaurantMenuResponse {
  id: string
  name: string
  city: string
  cuisine: string
  rating: number | null
  priceBand: number | null
  open: boolean
  canAcceptOrders: boolean
  openHours: string | null
  dishes: MenuDish[]
}

export interface CartRestaurantSummary {
  id: string
  name: string
  city: string
  cuisine: string
}

export interface CartItem {
  id: number
  dishId: string
  name: string
  quantity: number
  unitPrice: number
  subtotal: number
}

export interface CartResponse {
  cartId: string
  restaurant: CartRestaurantSummary | null
  items: CartItem[]
  totalAmount: number
  revision: number
  itemCount: number
}

export interface OrderPreviewItem {
  dishId: string
  name: string
  quantity: number
  unitPrice: number
  subtotal: number
}

export interface OrderPreviewResponse {
  confirmationId: string
  cartId: string
  cartRevision: number
  restaurantName: string
  items: OrderPreviewItem[]
  totalAmount: number
  currency: string
  expiresAt: string
  requiresAdditionalConfirmation: boolean
}

export interface PlaceOrderRequest {
  confirmationId: string
  highValueAcknowledgement: boolean
}

export interface OrderItemResponse {
  dishId: string
  name: string
  quantity: number
  unitPrice: number
  subtotal: number
}

export interface OrderResponse {
  orderId: string
  restaurantName: string | null
  items: OrderItemResponse[]
  totalAmount: number
  status: OrderStatus
  createdAt: string
  completedAt: string | null
}

export interface GenieToolCall {
  name: string
  outcome: string
}

export interface GenieChatRequest {
  conversationId: string
  message: string
}

export interface GenieChatResponse {
  conversationId: string
  reply: string
  toolCalls: GenieToolCall[]
}
