import { useEffect, useRef, useState, type FormEvent, type KeyboardEvent } from 'react'
import { Link } from 'react-router-dom'
import {
  ArrowRight,
  CheckCircle2,
  ChevronDown,
  ChevronUp,
  Loader2,
  Plus,
  SendHorizontal,
  ShieldCheck,
  ShoppingBag,
  Store,
  UtensilsCrossed,
} from 'lucide-react'
import { genieApi } from '../api/services'
import type { GenieToolCall } from '../api/types'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import { CART_MUTATING_TOOLS, GENIE_PROMPTS, TOOL_ACTIVITY_LABELS } from '../lib/constants'
import { formatAllergen, formatDiet, formatPrice } from '../lib/format'
import { MarkdownText } from '../components/genie/MarkdownText'
import { Badge } from '../components/ui/Badge'
import { Button } from '../components/ui/Button'
import { ErrorBanner } from '../components/ui/Feedback'

interface ChatMessage {
  id: string
  role: 'user' | 'assistant'
  text: string
  toolCalls?: GenieToolCall[]
  timestamp: string
}

function createConversationId(): string {
  if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
    return crypto.randomUUID()
  }
  return `conv-${Date.now()}-${Math.random().toString(36).slice(2, 9)}`
}

function formatTimeNow(): string {
  return new Intl.DateTimeFormat('en-IN', {
    hour: 'numeric',
    minute: '2-digit',
  }).format(new Date())
}

function ToolActivityRow({ toolCalls }: { toolCalls: GenieToolCall[] }) {
  const [expanded, setExpanded] = useState(false)
  if (toolCalls.length === 0) return null

  const uniqueNames = Array.from(new Set(toolCalls.map((t) => t.name)))

  return (
    <div className="mt-2 pt-2 border-t border-border/70">
      <button
        type="button"
        onClick={() => setExpanded((prev) => !prev)}
        className="inline-flex items-center gap-1.5 text-[11px] font-medium text-ink-muted hover:text-ink-secondary transition-colors"
      >
        <CheckCircle2 className="h-3 w-3 text-veg shrink-0" />
        <span>
          {uniqueNames.length === 1
            ? TOOL_ACTIVITY_LABELS[uniqueNames[0]] || uniqueNames[0].replace(/_/g, ' ')
            : `Used ${uniqueNames.length} ordering steps`}
        </span>
        {expanded ? <ChevronUp className="h-3 w-3" /> : <ChevronDown className="h-3 w-3" />}
      </button>

      {expanded && (
        <ul className="mt-2 flex flex-wrap gap-1.5">
          {toolCalls.map((call, idx) => (
            <li
              key={`${call.name}-${idx}`}
              className="inline-flex items-center gap-1 px-2 py-0.5 rounded-md bg-surface-muted text-[11px] text-ink-secondary"
            >
              <span className="font-medium">
                {TOOL_ACTIVITY_LABELS[call.name] || call.name.replace(/_/g, ' ')}
              </span>
              <span className="text-ink-muted">· {call.outcome}</span>
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}

export function GeniePage() {
  const { user } = useAuth()
  const { cart, refreshCart } = useCart()

  const [conversationId, setConversationId] = useState<string>(() => createConversationId())
  const [messages, setMessages] = useState<ChatMessage[]>([])
  const [input, setInput] = useState('')
  const [sending, setSending] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const bottomRef = useRef<HTMLDivElement>(null)
  const textareaRef = useRef<HTMLTextAreaElement>(null)

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages, sending])

  const sendMessage = async (rawText: string) => {
    const trimmed = rawText.trim()
    if (!trimmed || sending) return

    setError(null)
    setInput('')
    const userMsg: ChatMessage = {
      id: `u-${Date.now()}`,
      role: 'user',
      text: trimmed,
      timestamp: formatTimeNow(),
    }
    setMessages((prev) => [...prev, userMsg])
    setSending(true)

    try {
      const response = await genieApi.chat({
        conversationId,
        message: trimmed,
      })

      if (response.conversationId) {
        setConversationId(response.conversationId)
      }

      const assistantMsg: ChatMessage = {
        id: `a-${Date.now()}`,
        role: 'assistant',
        text: response.reply,
        toolCalls: response.toolCalls ?? [],
        timestamp: formatTimeNow(),
      }
      setMessages((prev) => [...prev, assistantMsg])

      const touchedCart = (response.toolCalls ?? []).some((tc) =>
        CART_MUTATING_TOOLS.has(tc.name)
      )
      if (touchedCart) {
        void refreshCart()
      }
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Genie could not respond right now. Please try again.'
      )
    } finally {
      setSending(false)
      textareaRef.current?.focus()
    }
  }

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault()
    void sendMessage(input)
  }

  const handleKeyDown = (e: KeyboardEvent<HTMLTextAreaElement>) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault()
      void sendMessage(input)
    }
  }

  const startNewChat = () => {
    setConversationId(createConversationId())
    setMessages([])
    setError(null)
    setInput('')
    textareaRef.current?.focus()
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-[calc(100vh-4rem)] flex flex-col lg:flex-row gap-6 py-4">
      {/* Left context rail (desktop) */}
      <aside className="hidden lg:flex lg:w-72 xl:w-80 shrink-0 flex-col gap-4 overflow-y-auto no-scrollbar">
        <div className="rounded-2xl bg-surface border border-border card-shadow p-4 space-y-3">
          <div className="flex items-center justify-between gap-2">
            <h2 className="font-display text-sm font-bold text-ink">Ordering assistant</h2>
            <Button variant="secondary" size="sm" onClick={startNewChat}>
              <Plus className="h-3.5 w-3.5" />
              New chat
            </Button>
          </div>
          <p className="text-xs text-ink-secondary leading-relaxed">
            Tell Genie what you feel like eating. It searches open restaurants, checks your diet and
            allergens, and prepares previews—never placing an order without your explicit
            confirmation.
          </p>
          <div className="flex items-start gap-2 rounded-lg bg-veg-soft px-3 py-2 text-[11px] text-veg font-medium">
            <ShieldCheck className="h-3.5 w-3.5 shrink-0 mt-0.5" />
            <span>Explicit confirmation required before every order.</span>
          </div>
        </div>

        {/* Active profile reference */}
        {user && (
          <div className="rounded-2xl bg-surface border border-border card-shadow p-4 space-y-2.5">
            <h3 className="text-xs font-bold text-ink-muted uppercase tracking-wider">
              Active profile
            </h3>
            <div className="flex flex-wrap gap-1.5">
              <Badge tone="success">{formatDiet(user.diet)}</Badge>
              {user.city && <Badge tone="neutral">{user.city}</Badge>}
              <Badge tone="neutral">{formatPrice(user.defaultBudget)} budget</Badge>
            </div>
            {user.allergens && user.allergens.length > 0 && (
              <p className="text-xs text-ink-secondary">
                Allergens avoided:{' '}
                <span className="font-medium text-ink">
                  {user.allergens.map(formatAllergen).join(', ')}
                </span>
              </p>
            )}
          </div>
        )}

        {/* Live cart reference */}
        <div className="rounded-2xl bg-surface border border-border card-shadow p-4 space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="text-xs font-bold text-ink-muted uppercase tracking-wider flex items-center gap-1.5">
              <ShoppingBag className="h-3.5 w-3.5 text-accent" />
              Current cart
            </h3>
            {cart && cart.itemCount > 0 && (
              <span className="text-xs font-bold text-ink tabular-nums">
                {formatPrice(cart.totalAmount)}
              </span>
            )}
          </div>

          {!cart || cart.items.length === 0 ? (
            <p className="text-xs text-ink-muted">Your cart is empty right now.</p>
          ) : (
            <div className="space-y-2.5">
              {cart.restaurant && (
                <Link
                  to={`/restaurants/${cart.restaurant.id}`}
                  className="flex items-center gap-2 text-xs font-semibold text-ink hover:text-accent transition-colors"
                >
                  <Store className="h-3.5 w-3.5 text-ink-muted shrink-0" />
                  <span className="truncate">{cart.restaurant.name}</span>
                </Link>
              )}
              <ul className="space-y-1 text-xs text-ink-secondary">
                {cart.items.slice(0, 4).map((item) => (
                  <li key={item.id} className="flex items-center justify-between gap-2">
                    <span className="truncate">
                      {item.quantity}× {item.name}
                    </span>
                    <span className="tabular-nums shrink-0">{formatPrice(item.subtotal)}</span>
                  </li>
                ))}
                {cart.items.length > 4 && (
                  <li className="text-[11px] text-ink-muted">
                    +{cart.items.length - 4} more items
                  </li>
                )}
              </ul>
              <Link
                to="/cart"
                className="inline-flex items-center gap-1 text-xs font-semibold text-accent hover:text-accent-hover"
              >
                Review &amp; checkout
                <ArrowRight className="h-3.5 w-3.5" />
              </Link>
            </div>
          )}
        </div>
      </aside>

      {/* Main chat conversation panel */}
      <section className="flex-1 min-w-0 flex flex-col rounded-2xl bg-surface border border-border card-shadow overflow-hidden">
        {/* Chat header */}
        <div className="px-5 h-14 border-b border-border flex items-center justify-between gap-3 shrink-0 bg-surface">
          <div className="flex items-center gap-2.5 min-w-0">
            <span className="inline-flex items-center justify-center w-8 h-8 rounded-lg bg-accent-soft text-accent shrink-0">
              <UtensilsCrossed className="h-4 w-4" />
            </span>
            <div className="min-w-0">
              <h1 className="font-display text-sm font-bold text-ink truncate">Twiggy Genie</h1>
              <p className="text-[11px] text-ink-muted truncate">
                Connected to live restaurants, menus, cart &amp; orders
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2">
            {cart && cart.itemCount > 0 && (
              <Link
                to="/cart"
                className="lg:hidden inline-flex items-center gap-1.5 h-8 px-2.5 rounded-lg bg-accent-soft text-accent text-xs font-semibold tabular-nums"
              >
                <ShoppingBag className="h-3.5 w-3.5" />
                {cart.itemCount}
              </Link>
            )}
            <Button
              variant="ghost"
              size="sm"
              onClick={startNewChat}
              className="lg:hidden"
            >
              <Plus className="h-3.5 w-3.5" />
              New
            </Button>
          </div>
        </div>

        {/* Scrollable conversation area */}
        <div className="flex-1 overflow-y-auto px-4 sm:px-6 py-5 space-y-5">
          {messages.length === 0 ? (
            <div className="h-full flex flex-col items-center justify-center text-center max-w-lg mx-auto py-6">
              <div className="w-12 h-12 rounded-2xl bg-accent-soft text-accent flex items-center justify-center mb-4">
                <UtensilsCrossed className="h-5 w-5" />
              </div>
              <h2 className="font-display text-xl font-bold text-ink">
                What would you like to order today?
              </h2>
              <p className="mt-2 text-sm text-ink-secondary leading-relaxed">
                Ask for dishes by cuisine, spice, budget, or delivery time. Genie checks your
                saved dietary preferences and allergens automatically.
              </p>

              <div className="mt-6 w-full grid grid-cols-1 sm:grid-cols-2 gap-2.5 text-left">
                {GENIE_PROMPTS.map((prompt) => (
                  <button
                    key={prompt}
                    type="button"
                    onClick={() => void sendMessage(prompt)}
                    className="rounded-xl border border-border bg-bg hover:bg-surface-muted hover:border-border-strong px-3.5 py-3 text-xs font-medium text-ink-secondary hover:text-ink transition-colors text-left leading-snug"
                  >
                    {prompt}
                  </button>
                ))}
              </div>
            </div>
          ) : (
            <div className="space-y-5 max-w-3xl mx-auto">
              {messages.map((msg) =>
                msg.role === 'user' ? (
                  <div key={msg.id} className="flex justify-end">
                    <div className="max-w-[85%] sm:max-w-[75%] space-y-1">
                      <div className="rounded-2xl rounded-tr-sm bg-accent text-accent-ink px-4 py-2.5 text-sm leading-relaxed">
                        {msg.text}
                      </div>
                      <p className="text-[10px] text-ink-muted text-right pr-1 tabular-nums">
                        {msg.timestamp}
                      </p>
                    </div>
                  </div>
                ) : (
                  <div key={msg.id} className="flex items-start gap-3">
                    <span className="inline-flex items-center justify-center w-7 h-7 rounded-lg bg-accent-soft text-accent shrink-0 mt-0.5">
                      <UtensilsCrossed className="h-3.5 w-3.5" />
                    </span>
                    <div className="min-w-0 flex-1 max-w-[88%] sm:max-w-[82%]">
                      <div className="rounded-2xl rounded-tl-sm bg-bg border border-border px-4 py-3 text-ink-secondary">
                        <MarkdownText text={msg.text} />
                        {msg.toolCalls && msg.toolCalls.length > 0 && (
                          <ToolActivityRow toolCalls={msg.toolCalls} />
                        )}
                      </div>
                      <p className="mt-1 text-[10px] text-ink-muted pl-1 tabular-nums">
                        Genie · {msg.timestamp}
                      </p>
                    </div>
                  </div>
                )
              )}

              {sending && (
                <div className="flex items-start gap-3">
                  <span className="inline-flex items-center justify-center w-7 h-7 rounded-lg bg-accent-soft text-accent shrink-0">
                    <UtensilsCrossed className="h-3.5 w-3.5" />
                  </span>
                  <div className="rounded-2xl rounded-tl-sm bg-bg border border-border px-4 py-3 inline-flex items-center gap-2 text-xs text-ink-muted">
                    <Loader2 className="h-3.5 w-3.5 animate-spin text-accent" />
                    Checking menus and options...
                  </div>
                </div>
              )}

              <div ref={bottomRef} />
            </div>
          )}
        </div>

        {/* Inline error */}
        {error && (
          <div className="px-4 sm:px-6 pb-2">
            <ErrorBanner message={error} onDismiss={() => setError(null)} />
          </div>
        )}

        {/* Composer */}
        <form
          onSubmit={handleSubmit}
          className="px-4 sm:px-6 py-3.5 border-t border-border bg-surface shrink-0"
        >
          <div className="max-w-3xl mx-auto flex items-end gap-2.5">
            <textarea
              ref={textareaRef}
              rows={1}
              value={input}
              onChange={(e) => setInput(e.target.value)}
              onKeyDown={handleKeyDown}
              disabled={sending}
              placeholder="Ask for a dish, cuisine, budget, or check your order..."
              className="flex-1 resize-none max-h-32 min-h-[42px] px-3.5 py-2.5 rounded-xl bg-bg text-ink placeholder:text-ink-muted text-sm border border-border hover:border-border-strong focus:outline-none focus:ring-2 focus:ring-accent/25 focus:border-accent disabled:opacity-60"
            />
            <Button
              type="submit"
              variant="primary"
              disabled={!input.trim() || sending}
              aria-label="Send message"
              className="h-[42px] px-4 rounded-xl shrink-0"
            >
              <SendHorizontal className="h-4 w-4" />
              <span className="hidden sm:inline">Send</span>
            </Button>
          </div>
          <p className="max-w-3xl mx-auto mt-1.5 text-[11px] text-ink-muted">
            Press Enter to send. Orders are never placed until you explicitly review and confirm.
          </p>
        </form>
      </section>
    </div>
  )
}
