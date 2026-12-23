import { useEffect, useRef, useState } from 'react'
import { Link, NavLink, useNavigate } from 'react-router-dom'
import {
  ChevronDown,
  LogOut,
  MapPin,
  MessageSquareText,
  Moon,
  ReceiptText,
  ShoppingBag,
  Sun,
  User,
  UtensilsCrossed,
} from 'lucide-react'
import { useTheme } from '../../context/ThemeContext'
import { useAuth } from '../../context/AuthContext'
import { useCart } from '../../context/CartContext'
import { formatAllergen, formatDiet, formatPrice } from '../../lib/format'
import { Badge } from '../ui/Badge'

export function ThemeToggle({ className = '' }: { className?: string }) {
  const { theme, toggleTheme } = useTheme()
  const isDark = theme === 'dark'

  return (
    <button
      type="button"
      onClick={toggleTheme}
      aria-label={isDark ? 'Switch to light theme' : 'Switch to dark theme'}
      title={isDark ? 'Switch to light theme' : 'Switch to dark theme'}
      className={`inline-flex items-center justify-center w-9 h-9 rounded-lg border border-border bg-surface text-ink-secondary hover:text-ink hover:bg-surface-muted transition-colors duration-150 ${className}`}
    >
      {isDark ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
    </button>
  )
}

export function BrandMark() {
  return (
    <Link to="/" className="inline-flex items-center gap-2.5 shrink-0 group">
      <span className="inline-flex items-center justify-center w-8 h-8 rounded-lg bg-accent text-accent-ink transition-transform duration-150 group-hover:scale-[1.03]">
        <UtensilsCrossed className="h-4 w-4" strokeWidth={2.25} />
      </span>
      <span className="font-display font-extrabold text-[17px] tracking-tight text-ink">
        Twiggy <span className="text-accent">Genie</span>
      </span>
    </Link>
  )
}

const navLinkClass = ({ isActive }: { isActive: boolean }) =>
  `inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-sm font-medium transition-colors duration-150 ${
    isActive
      ? 'text-accent bg-accent-soft font-semibold'
      : 'text-ink-secondary hover:text-ink hover:bg-surface-muted'
  }`

export function Header() {
  const { user, logout } = useAuth()
  const { cart, setDrawerOpen } = useCart()
  const navigate = useNavigate()
  const [menuOpen, setMenuOpen] = useState(false)
  const menuRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    if (!menuOpen) return
    const handleClickOutside = (event: MouseEvent) => {
      if (menuRef.current && !menuRef.current.contains(event.target as Node)) {
        setMenuOpen(false)
      }
    }
    const handleEscape = (event: KeyboardEvent) => {
      if (event.key === 'Escape') setMenuOpen(false)
    }
    document.addEventListener('mousedown', handleClickOutside)
    document.addEventListener('keydown', handleEscape)
    return () => {
      document.removeEventListener('mousedown', handleClickOutside)
      document.removeEventListener('keydown', handleEscape)
    }
  }, [menuOpen])

  const itemCount = cart?.itemCount ?? 0
  const totalAmount = cart?.totalAmount ?? 0

  return (
    <header className="sticky top-0 z-40 surface-header">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between gap-4">
        <div className="flex items-center gap-6 min-w-0">
          <BrandMark />

          {user && (
            <nav aria-label="Primary" className="hidden md:flex items-center gap-1">
              <NavLink to="/" end className={navLinkClass}>
                Restaurants
              </NavLink>
              <NavLink to="/genie" className={navLinkClass}>
                <MessageSquareText className="h-4 w-4" />
                Genie
              </NavLink>
              <NavLink to="/orders" className={navLinkClass}>
                <ReceiptText className="h-4 w-4" />
                Orders
              </NavLink>
            </nav>
          )}
        </div>

        <div className="flex items-center gap-2 sm:gap-2.5 shrink-0">
          {user && user.city && (
            <Link
              to="/"
              className="hidden lg:inline-flex items-center gap-1.5 text-xs font-medium text-ink-secondary hover:text-ink px-2.5 py-1.5 rounded-lg hover:bg-surface-muted transition-colors"
              title="Your default delivery city"
            >
              <MapPin className="h-3.5 w-3.5 text-accent" />
              <span>{user.city}</span>
            </Link>
          )}

          <ThemeToggle />

          {user && (
            <>
              <button
                type="button"
                onClick={() => setDrawerOpen(true)}
                aria-label={`Open cart with ${itemCount} items`}
                className="inline-flex items-center gap-2 h-9 px-3 rounded-lg border border-border bg-surface text-ink hover:bg-surface-muted transition-colors duration-150"
              >
                <span className="relative inline-flex">
                  <ShoppingBag className="h-4 w-4 text-ink-secondary" />
                  {itemCount > 0 && (
                    <span className="absolute -top-1.5 -right-2 min-w-[16px] h-4 px-1 rounded-full bg-accent text-accent-ink text-[10px] font-bold flex items-center justify-center tabular-nums">
                      {itemCount}
                    </span>
                  )}
                </span>
                <span className="hidden sm:inline text-xs font-semibold tabular-nums">
                  {itemCount > 0 ? formatPrice(totalAmount) : 'Cart'}
                </span>
              </button>

              <div className="relative" ref={menuRef}>
                <button
                  type="button"
                  onClick={() => setMenuOpen((prev) => !prev)}
                  aria-expanded={menuOpen}
                  aria-haspopup="menu"
                  className="inline-flex items-center gap-1.5 h-9 pl-2 pr-2.5 rounded-lg border border-border bg-surface text-ink hover:bg-surface-muted transition-colors duration-150"
                >
                  <span className="inline-flex items-center justify-center w-6 h-6 rounded-full bg-surface-muted text-ink-secondary">
                    <User className="h-3.5 w-3.5" />
                  </span>
                  <ChevronDown className="h-3.5 w-3.5 text-ink-muted hidden sm:block" />
                </button>

                {menuOpen && (
                  <div
                    role="menu"
                    className="absolute right-0 mt-2 w-72 rounded-xl bg-surface-elevated border border-border elevation-lg p-3 animate-fade-in"
                  >
                    <div className="pb-3 border-b border-border">
                      <p className="text-sm font-semibold text-ink truncate">{user.email}</p>
                      <div className="mt-2 flex flex-wrap gap-1.5">
                        <Badge tone="success">{formatDiet(user.diet)}</Badge>
                        {user.city && <Badge tone="neutral">{user.city}</Badge>}
                        <Badge tone="neutral">Budget {formatPrice(user.defaultBudget)}</Badge>
                      </div>
                      {user.allergens && user.allergens.length > 0 && (
                        <p className="mt-2 text-[11px] text-ink-muted leading-relaxed">
                          Avoiding:{' '}
                          <span className="text-ink-secondary font-medium">
                            {user.allergens.map(formatAllergen).join(', ')}
                          </span>
                        </p>
                      )}
                    </div>

                    <div className="pt-2 space-y-0.5">
                      <button
                        type="button"
                        role="menuitem"
                        onClick={() => {
                          setMenuOpen(false)
                          navigate('/orders')
                        }}
                        className="w-full flex items-center gap-2.5 px-2.5 py-2 rounded-lg text-sm text-ink-secondary hover:text-ink hover:bg-surface-muted transition-colors"
                      >
                        <ReceiptText className="h-4 w-4" />
                        My orders
                      </button>
                      <button
                        type="button"
                        role="menuitem"
                        onClick={() => {
                          setMenuOpen(false)
                          navigate('/cart')
                        }}
                        className="w-full flex items-center gap-2.5 px-2.5 py-2 rounded-lg text-sm text-ink-secondary hover:text-ink hover:bg-surface-muted transition-colors"
                      >
                        <ShoppingBag className="h-4 w-4" />
                        Cart &amp; checkout
                      </button>
                      <button
                        type="button"
                        role="menuitem"
                        onClick={() => {
                          setMenuOpen(false)
                          logout()
                          navigate('/login')
                        }}
                        className="w-full flex items-center gap-2.5 px-2.5 py-2 rounded-lg text-sm text-danger hover:bg-danger-soft transition-colors"
                      >
                        <LogOut className="h-4 w-4" />
                        Sign out
                      </button>
                    </div>
                  </div>
                )}
              </div>
            </>
          )}
        </div>
      </div>
    </header>
  )
}
