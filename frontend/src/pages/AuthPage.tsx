import { useState, type FormEvent } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { ShieldCheck, Clock, MapPin } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import { BrandMark, ThemeToggle } from '../components/layout/Header'
import { Button } from '../components/ui/Button'
import { Input, Select } from '../components/ui/Field'
import { ErrorBanner } from '../components/ui/Feedback'
import { ALLERGENS, CITIES, DIET_OPTIONS } from '../lib/constants'
import { HERO_SPREAD_IMAGE } from '../lib/images'
import type { RegisterRequest } from '../api/types'

export function AuthPage({ mode }: { mode: 'login' | 'register' }) {
  const { user, login, register, sessionNotice, clearSessionNotice } = useAuth()
  const { pushToast } = useCart()
  const navigate = useNavigate()

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [city, setCity] = useState<string>(CITIES[0])
  const [address, setAddress] = useState('')
  const [diet, setDiet] = useState<RegisterRequest['diet']>('veg')
  const [allergens, setAllergens] = useState<string[]>([])
  const [defaultBudget, setDefaultBudget] = useState('500')
  const [error, setError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  if (user) {
    return <Navigate to="/" replace />
  }

  const toggleAllergen = (value: string) => {
    setAllergens((prev) =>
      prev.includes(value) ? prev.filter((item) => item !== value) : [...prev, value]
    )
  }

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    setError(null)
    clearSessionNotice()

    if (!email.trim() || !password) {
      setError('Please enter your email address and password.')
      return
    }

    setSubmitting(true)
    try {
      if (mode === 'login') {
        await login({ email: email.trim(), password })
      } else {
        const parsedBudget = Number(defaultBudget)
        if (!Number.isFinite(parsedBudget) || parsedBudget <= 0) {
          setError('Please enter a positive default budget in INR.')
          setSubmitting(false)
          return
        }
        await register({
          email: email.trim(),
          password,
          city,
          address: address.trim(),
          diet,
          allergens,
          defaultBudget: Math.round(parsedBudget),
        })
        pushToast('Account created successfully. Welcome to Twiggy Genie!', 'success')
      }
      navigate('/', { replace: true })
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Authentication failed. Please try again.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="min-h-screen grid lg:grid-cols-12 bg-bg text-ink">
      {/* Left editorial food photography panel */}
      <div className="relative hidden lg:flex lg:col-span-6 xl:col-span-7 overflow-hidden bg-surface-muted">
        <img
          src={HERO_SPREAD_IMAGE}
          alt="Fresh Indian dinner spread with biryani, dosa, butter chicken, and naan"
          className="absolute inset-0 w-full h-full object-cover"
        />
        <div
          className="absolute inset-0"
          style={{
            background:
              'linear-gradient(to top, rgba(16, 14, 12, 0.88) 0%, rgba(16, 14, 12, 0.36) 45%, rgba(16, 14, 12, 0.18) 100%)',
          }}
        />
        <div className="relative z-10 flex flex-col justify-between p-10 xl:p-14 w-full text-white">
          <div className="inline-flex items-center gap-2.5 self-start bg-black/35 backdrop-blur-sm px-3.5 py-2 rounded-xl border border-white/15">
            <span className="font-display font-extrabold text-base tracking-tight">
              Twiggy <span className="text-[#ff835d]">Genie</span>
            </span>
          </div>

          <div className="max-w-lg">
            <h1 className="font-display text-3xl xl:text-4xl font-extrabold leading-tight tracking-tight">
              Local kitchens, matched to the way you actually eat.
            </h1>
            <p className="mt-3 text-[15px] text-white/85 leading-relaxed">
              Browse menus filtered by your dietary preference and allergens, compare honest delivery
              times, and order directly or through natural conversation.
            </p>
            <div className="mt-7 grid grid-cols-3 gap-4 border-t border-white/20 pt-5 text-xs text-white/90">
              <div className="flex items-start gap-2">
                <ShieldCheck className="h-4 w-4 text-[#ff9370] shrink-0 mt-0.5" />
                <span>Server-checked allergen safety</span>
              </div>
              <div className="flex items-start gap-2">
                <MapPin className="h-4 w-4 text-[#ff9370] shrink-0 mt-0.5" />
                <span>120 restaurants across 6 cities</span>
              </div>
              <div className="flex items-start gap-2">
                <Clock className="h-4 w-4 text-[#ff9370] shrink-0 mt-0.5" />
                <span>Live step-by-step tracking</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Right form panel */}
      <div className="lg:col-span-6 xl:col-span-5 flex flex-col justify-between px-5 py-6 sm:px-10 lg:px-12">
        <div className="flex items-center justify-between">
          <div className="lg:invisible">
            <BrandMark />
          </div>
          <ThemeToggle />
        </div>

        <div className="w-full max-w-md mx-auto my-8">
          <div className="mb-6">
            <h2 className="font-display text-2xl font-extrabold text-ink">
              {mode === 'login' ? 'Sign in to your account' : 'Create your account'}
            </h2>
            <p className="mt-1.5 text-sm text-ink-secondary">
              {mode === 'login'
                ? 'Welcome back. Pick up your order or discover something new nearby.'
                : 'Tell us your city and dietary preferences so every menu is tailored to you.'}
            </p>
          </div>

          {(error || sessionNotice) && (
            <ErrorBanner
              message={error || sessionNotice || ''}
              onDismiss={() => {
                setError(null)
                clearSessionNotice()
              }}
              className="mb-5"
            />
          )}

          <form onSubmit={handleSubmit} className="space-y-4">
            <Input
              label="Email address"
              type="email"
              autoComplete="email"
              placeholder="you@example.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
            <Input
              label="Password"
              type="password"
              autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
              placeholder={mode === 'login' ? 'Enter your password' : 'Create a password'}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />

            {mode === 'register' && (
              <>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <Select
                    label="Delivery city"
                    value={city}
                    onChange={(e) => setCity(e.target.value)}
                  >
                    {CITIES.map((c) => (
                      <option key={c} value={c}>
                        {c}
                      </option>
                    ))}
                  </Select>
                  <Input
                    label="Default budget (INR)"
                    type="number"
                    min={50}
                    step={50}
                    value={defaultBudget}
                    onChange={(e) => setDefaultBudget(e.target.value)}
                    required
                  />
                </div>

                <Input
                  label="Delivery address"
                  type="text"
                  placeholder="Street, neighbourhood, landmark (optional)"
                  value={address}
                  onChange={(e) => setAddress(e.target.value)}
                />

                <div>
                  <span className="block text-xs font-semibold text-ink-secondary mb-2">
                    Dietary preference
                  </span>
                  <div className="grid grid-cols-2 gap-2">
                    {DIET_OPTIONS.map((option) => {
                      const active = diet === option.value
                      return (
                        <button
                          key={option.value}
                          type="button"
                          onClick={() => setDiet(option.value)}
                          className={`text-left px-3 py-2.5 rounded-lg border transition-colors ${
                            active
                              ? 'border-accent bg-accent-soft text-ink'
                              : 'border-border bg-surface text-ink-secondary hover:border-border-strong'
                          }`}
                        >
                          <p className={`text-xs font-bold ${active ? 'text-accent' : 'text-ink'}`}>
                            {option.label}
                          </p>
                          <p className="text-[11px] text-ink-muted mt-0.5">{option.description}</p>
                        </button>
                      )
                    })}
                  </div>
                </div>

                <div>
                  <span className="block text-xs font-semibold text-ink-secondary mb-2">
                    Allergens to avoid <span className="font-normal text-ink-muted">(optional)</span>
                  </span>
                  <div className="flex flex-wrap gap-1.5">
                    {ALLERGENS.map((item) => {
                      const selected = allergens.includes(item.value)
                      return (
                        <button
                          key={item.value}
                          type="button"
                          onClick={() => toggleAllergen(item.value)}
                          className={`px-3 py-1.5 rounded-full text-xs font-medium border transition-colors ${
                            selected
                              ? 'bg-danger-soft border-danger/35 text-danger font-semibold'
                              : 'bg-surface border-border text-ink-secondary hover:border-border-strong'
                          }`}
                        >
                          {item.label}
                        </button>
                      )
                    })}
                  </div>
                </div>
              </>
            )}

            <Button
              type="submit"
              variant="primary"
              size="lg"
              loading={submitting}
              className="w-full mt-2"
            >
              {mode === 'login' ? 'Sign in' : 'Create account'}
            </Button>
          </form>

          <p className="mt-6 text-center text-sm text-ink-secondary">
            {mode === 'login' ? (
              <>
                New to Twiggy Genie?{' '}
                <Link
                  to="/register"
                  className="font-semibold text-accent hover:text-accent-hover transition-colors"
                >
                  Create an account
                </Link>
              </>
            ) : (
              <>
                Already have an account?{' '}
                <Link
                  to="/login"
                  className="font-semibold text-accent hover:text-accent-hover transition-colors"
                >
                  Sign in
                </Link>
              </>
            )}
          </p>
        </div>

        <p className="text-center text-xs text-ink-muted">
          © {new Date().getFullYear()} Twiggy Genie · Authenticated via secure JWT
        </p>
      </div>
    </div>
  )
}
