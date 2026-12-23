import { type ReactNode } from 'react'
import { NavLink, useLocation } from 'react-router-dom'
import { Compass, MessageSquareText, ReceiptText, ShoppingBag } from 'lucide-react'
import { Header } from './Header'
import { CartDrawer } from './CartDrawer'
import { ToastContainer } from '../ui/Feedback'
import { useCart } from '../../context/CartContext'

export function AppShell({ children }: { children: ReactNode }) {
  const { cart, setDrawerOpen } = useCart()
  const location = useLocation()
  const isGenieRoute = location.pathname.startsWith('/genie')
  const itemCount = cart?.itemCount ?? 0

  return (
    <div className="min-h-screen flex flex-col bg-bg text-ink">
      <Header />

      <main className={`flex-1 ${isGenieRoute ? 'pb-16 md:pb-0' : 'pb-20 md:pb-12'}`}>
        {children}
      </main>

      {!isGenieRoute && (
        <footer className="hidden md:block border-t border-border bg-surface/60 mt-auto">
          <div className="max-w-7xl mx-auto px-6 lg:px-8 py-7 flex flex-col sm:flex-row items-center justify-between gap-4 text-xs text-ink-muted">
            <div className="flex items-center gap-3">
              <span className="font-display font-bold text-ink">Twiggy Genie</span>
              <span>·</span>
              <span>Dietary-aware local food ordering across India.</span>
            </div>
            <p>Prices, compatibility, and order confirmation are verified server-side.</p>
          </div>
        </footer>
      )}

      {/* Mobile bottom navigation */}
      <nav
        aria-label="Mobile navigation"
        className="md:hidden fixed bottom-0 inset-x-0 z-40 h-16 bg-surface/95 backdrop-blur-md border-t border-border grid grid-cols-4"
      >
        <NavLink
          to="/"
          end
          className={({ isActive }) =>
            `flex flex-col items-center justify-center gap-1 text-[11px] font-medium ${
              isActive ? 'text-accent font-semibold' : 'text-ink-muted'
            }`
          }
        >
          <Compass className="h-5 w-5" />
          Explore
        </NavLink>
        <NavLink
          to="/genie"
          className={({ isActive }) =>
            `flex flex-col items-center justify-center gap-1 text-[11px] font-medium ${
              isActive ? 'text-accent font-semibold' : 'text-ink-muted'
            }`
          }
        >
          <MessageSquareText className="h-5 w-5" />
          Genie
        </NavLink>
        <button
          type="button"
          onClick={() => setDrawerOpen(true)}
          className="relative flex flex-col items-center justify-center gap-1 text-[11px] font-medium text-ink-muted"
        >
          <span className="relative">
            <ShoppingBag className="h-5 w-5" />
            {itemCount > 0 && (
              <span className="absolute -top-1.5 -right-2.5 min-w-[16px] h-4 px-1 rounded-full bg-accent text-accent-ink text-[10px] font-bold flex items-center justify-center tabular-nums">
                {itemCount}
              </span>
            )}
          </span>
          Cart
        </button>
        <NavLink
          to="/orders"
          className={({ isActive }) =>
            `flex flex-col items-center justify-center gap-1 text-[11px] font-medium ${
              isActive ? 'text-accent font-semibold' : 'text-ink-muted'
            }`
          }
        >
          <ReceiptText className="h-5 w-5" />
          Orders
        </NavLink>
      </nav>

      <CartDrawer />
      <ToastContainer />
    </div>
  )
}
