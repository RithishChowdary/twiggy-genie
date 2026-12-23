import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from 'react'
import { ApiError } from '../api/client'
import { cartApi } from '../api/services'
import type { CartResponse } from '../api/types'
import { useAuth } from './AuthContext'

export interface ToastMessage {
  id: number
  message: string
  tone: 'success' | 'error' | 'info'
}

interface CartContextValue {
  cart: CartResponse | null
  loading: boolean
  mutating: boolean
  error: string | null
  drawerOpen: boolean
  setDrawerOpen: (open: boolean) => void
  refreshCart: () => Promise<CartResponse | null>
  addItem: (dishId: string, quantity?: number, dishName?: string) => Promise<boolean>
  updateQuantity: (itemId: number, quantity: number) => Promise<void>
  removeItem: (itemId: number) => Promise<void>
  clearCart: () => Promise<void>
  getItemByDishId: (dishId: string) => CartResponse['items'][number] | undefined
  clearError: () => void
  toasts: ToastMessage[]
  pushToast: (message: string, tone?: ToastMessage['tone']) => void
  dismissToast: (id: number) => void
}

const CartContext = createContext<CartContextValue | null>(null)

export function CartProvider({ children }: { children: ReactNode }) {
  const { user, token } = useAuth()
  const [cart, setCart] = useState<CartResponse | null>(null)
  const [loading, setLoading] = useState(false)
  const [mutating, setMutating] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [drawerOpen, setDrawerOpen] = useState(false)
  const [toasts, setToasts] = useState<ToastMessage[]>([])

  const dismissToast = useCallback((id: number) => {
    setToasts((prev) => prev.filter((item) => item.id !== id))
  }, [])

  const pushToast = useCallback(
    (message: string, tone: ToastMessage['tone'] = 'info') => {
      const id = Date.now() + Math.floor(Math.random() * 1000)
      setToasts((prev) => [...prev.slice(-2), { id, message, tone }])
      window.setTimeout(() => {
        dismissToast(id)
      }, 3600)
    },
    [dismissToast]
  )

  const refreshCart = useCallback(async () => {
    if (!token || !user) {
      setCart(null)
      return null
    }
    setLoading(true)
    setError(null)
    try {
      const data = await cartApi.get()
      setCart(data)
      return data
    } catch (err) {
      if (err instanceof ApiError && err.status === 401) {
        setCart(null)
      } else {
        setError(err instanceof Error ? err.message : 'Unable to load your cart.')
      }
      return null
    } finally {
      setLoading(false)
    }
  }, [token, user])

  useEffect(() => {
    if (token && user) {
      void refreshCart()
    } else {
      setCart(null)
      setDrawerOpen(false)
      setError(null)
    }
  }, [token, user, refreshCart])

  const addItem = useCallback(
    async (dishId: string, quantity = 1, dishName?: string) => {
      setMutating(true)
      setError(null)
      try {
        const updated = await cartApi.addItem(dishId, quantity)
        setCart(updated)
        pushToast(
          dishName ? `Added ${dishName} to your cart` : 'Added item to your cart',
          'success'
        )
        return true
      } catch (err) {
        const message = err instanceof Error ? err.message : 'Could not add item to cart.'
        setError(message)
        pushToast(message, 'error')
        return false
      } finally {
        setMutating(false)
      }
    },
    [pushToast]
  )

  const updateQuantity = useCallback(
    async (itemId: number, quantity: number) => {
      setMutating(true)
      setError(null)
      try {
        const updated =
          quantity <= 0 ? await cartApi.removeItem(itemId) : await cartApi.updateItem(itemId, quantity)
        setCart(updated)
      } catch (err) {
        const message = err instanceof Error ? err.message : 'Could not update item quantity.'
        setError(message)
        pushToast(message, 'error')
      } finally {
        setMutating(false)
      }
    },
    [pushToast]
  )

  const removeItem = useCallback(
    async (itemId: number) => {
      setMutating(true)
      setError(null)
      try {
        const updated = await cartApi.removeItem(itemId)
        setCart(updated)
        pushToast('Removed item from cart', 'info')
      } catch (err) {
        const message = err instanceof Error ? err.message : 'Could not remove item.'
        setError(message)
        pushToast(message, 'error')
      } finally {
        setMutating(false)
      }
    },
    [pushToast]
  )

  const clearCart = useCallback(async () => {
    setMutating(true)
    setError(null)
    try {
      const updated = await cartApi.clear()
      setCart(updated)
      pushToast('Cart cleared', 'info')
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Could not clear cart.'
      setError(message)
      pushToast(message, 'error')
    } finally {
      setMutating(false)
    }
  }, [pushToast])

  const getItemByDishId = useCallback(
    (dishId: string) => cart?.items.find((item) => item.dishId === dishId),
    [cart]
  )

  const clearError = useCallback(() => setError(null), [])

  const value = useMemo(
    () => ({
      cart,
      loading,
      mutating,
      error,
      drawerOpen,
      setDrawerOpen,
      refreshCart,
      addItem,
      updateQuantity,
      removeItem,
      clearCart,
      getItemByDishId,
      clearError,
      toasts,
      pushToast,
      dismissToast,
    }),
    [
      cart,
      loading,
      mutating,
      error,
      drawerOpen,
      refreshCart,
      addItem,
      updateQuantity,
      removeItem,
      clearCart,
      getItemByDishId,
      clearError,
      toasts,
      pushToast,
      dismissToast,
    ]
  )

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>
}

export function useCart() {
  const ctx = useContext(CartContext)
  if (!ctx) throw new Error('useCart must be used within CartProvider')
  return ctx
}
