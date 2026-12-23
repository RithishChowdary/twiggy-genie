import { apiRequest } from './client'
import type {
  CartResponse,
  GenieChatRequest,
  GenieChatResponse,
  LoginRequest,
  OrderPreviewResponse,
  OrderResponse,
  PlaceOrderRequest,
  RegisterRequest,
  RestaurantMenuResponse,
  RestaurantSearchParams,
  RestaurantSearchResponse,
  TokenResponse,
  UserMeResponse,
} from './types'

export const authApi = {
  register(payload: RegisterRequest) {
    return apiRequest<TokenResponse>('/api/auth/register', {
      method: 'POST',
      auth: false,
      body: JSON.stringify(payload),
    })
  },
  login(payload: LoginRequest) {
    return apiRequest<TokenResponse>('/api/auth/login', {
      method: 'POST',
      auth: false,
      body: JSON.stringify(payload),
    })
  },
  me() {
    return apiRequest<UserMeResponse>('/api/auth/me')
  },
}

export const restaurantApi = {
  search(params: RestaurantSearchParams) {
    return apiRequest<RestaurantSearchResponse[]>('/api/restaurants', {
      params: {
        city: params.city,
        cuisine: params.cuisine,
        minRating: params.minRating,
        maxPriceBand: params.maxPriceBand,
        maxDishPrice: params.maxDishPrice,
        vegOnly: params.vegOnly ? true : undefined,
        maxDeliveryMinutes: params.maxDeliveryMinutes,
      },
    })
  },
  menu(restaurantId: string) {
    return apiRequest<RestaurantMenuResponse>(`/api/restaurants/${encodeURIComponent(restaurantId)}/menu`)
  },
}

export const cartApi = {
  get() {
    return apiRequest<CartResponse>('/api/cart')
  },
  addItem(dishId: string, quantity: number) {
    return apiRequest<CartResponse>('/api/cart/items', {
      method: 'POST',
      body: JSON.stringify({ dishId, quantity }),
    })
  },
  updateItem(itemId: number, quantity: number) {
    return apiRequest<CartResponse>(`/api/cart/items/${itemId}`, {
      method: 'PATCH',
      body: JSON.stringify({ quantity }),
    })
  },
  removeItem(itemId: number) {
    return apiRequest<CartResponse>(`/api/cart/items/${itemId}`, {
      method: 'DELETE',
    })
  },
  clear() {
    return apiRequest<CartResponse>('/api/cart', {
      method: 'DELETE',
    })
  },
}

export const orderApi = {
  preview() {
    return apiRequest<OrderPreviewResponse>('/api/orders/preview', {
      method: 'POST',
    })
  },
  place(payload: PlaceOrderRequest) {
    return apiRequest<OrderResponse>('/api/orders/place', {
      method: 'POST',
      body: JSON.stringify(payload),
    })
  },
  list() {
    return apiRequest<OrderResponse[]>('/api/orders')
  },
  get(orderId: string) {
    return apiRequest<OrderResponse>(`/api/orders/${encodeURIComponent(orderId)}`)
  },
  cancel(orderId: string) {
    return apiRequest<OrderResponse>(`/api/orders/${encodeURIComponent(orderId)}/cancel`, {
      method: 'POST',
    })
  },
}

export const genieApi = {
  chat(payload: GenieChatRequest) {
    return apiRequest<GenieChatResponse>('/api/genie/chat', {
      method: 'POST',
      body: JSON.stringify(payload),
    })
  },
}
