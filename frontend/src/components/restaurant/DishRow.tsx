import { AlertTriangle, Clock, Flame, Minus, Plus, Star } from 'lucide-react'
import type { MenuDish } from '../../api/types'
import { formatAllergen, formatPrice } from '../../lib/format'
import { Badge, DietIndicator } from '../ui/Badge'

interface DishRowProps {
  dish: MenuDish
  quantity: number
  canAdd: boolean
  disabledReason?: string
  mutating: boolean
  onAdd: () => void
  onIncrease: () => void
  onDecrease: () => void
}

export function DishRow({
  dish,
  quantity,
  canAdd,
  disabledReason,
  mutating,
  onAdd,
  onIncrease,
  onDecrease,
}: DishRowProps) {
  const spiceLevel = Math.max(0, Math.min(5, dish.spiceLevel ?? 0))

  return (
    <article
      className={`py-5 flex items-start justify-between gap-4 border-b border-border last:border-b-0 ${
        !dish.compatible ? 'opacity-75' : ''
      }`}
    >
      <div className="min-w-0 flex-1 space-y-1.5">
        <div className="flex flex-wrap items-center gap-2">
          <DietIndicator dishType={dish.dishType} />
          {dish.jainFriendly && <Badge tone="success">Jain</Badge>}
          {!dish.compatible && (
            <Badge tone="danger">
              <AlertTriangle className="h-3 w-3" />
              Restricted by profile
            </Badge>
          )}
        </div>

        <h3 className="text-[15px] font-bold text-ink leading-snug">{dish.name}</h3>

        <div className="flex flex-wrap items-center gap-x-3 gap-y-1 text-sm">
          <span className="font-semibold text-ink tabular-nums">{formatPrice(dish.price)}</span>
          {dish.rating != null && (
            <span className="inline-flex items-center gap-1 text-xs font-medium text-ink-secondary tabular-nums">
              <Star className="h-3 w-3 fill-warning text-warning" />
              {dish.rating.toFixed(1)}
            </span>
          )}
          {dish.preparationMinutes != null && (
            <span className="inline-flex items-center gap-1 text-xs text-ink-muted tabular-nums">
              <Clock className="h-3 w-3" />
              {dish.preparationMinutes} min
            </span>
          )}
          {spiceLevel > 0 && (
            <span
              className="inline-flex items-center gap-0.5 text-xs text-ink-muted"
              title={`Spice level ${spiceLevel} of 5`}
              aria-label={`Spice level ${spiceLevel} out of 5`}
            >
              {Array.from({ length: Math.min(spiceLevel, 3) }).map((_, i) => (
                <Flame
                  key={i}
                  className={`h-3 w-3 ${
                    spiceLevel >= 4 ? 'text-danger fill-danger/80' : 'text-accent fill-accent/70'
                  }`}
                />
              ))}
              <span className="ml-0.5 text-[11px] tabular-nums">
                {spiceLevel <= 2 ? 'Mild' : spiceLevel === 3 ? 'Medium' : 'Spicy'}
              </span>
            </span>
          )}
        </div>

        {dish.allergens && dish.allergens.length > 0 && (
          <p className="text-xs text-ink-muted leading-relaxed">
            Contains:{' '}
            <span className="text-ink-secondary font-medium">
              {dish.allergens.map(formatAllergen).join(', ')}
            </span>
          </p>
        )}
      </div>

      <div className="flex flex-col items-end gap-1.5 shrink-0 pt-1">
        {quantity > 0 ? (
          <div className="inline-flex items-center h-9 rounded-lg border border-accent bg-accent-soft">
            <button
              type="button"
              disabled={mutating}
              onClick={onDecrease}
              aria-label={`Remove one ${dish.name}`}
              className="w-8 h-full inline-flex items-center justify-center text-accent hover:bg-accent/10 rounded-l-lg disabled:opacity-40"
            >
              <Minus className="h-3.5 w-3.5" />
            </button>
            <span className="w-7 text-center text-xs font-bold text-accent tabular-nums">
              {quantity}
            </span>
            <button
              type="button"
              disabled={mutating || !canAdd}
              onClick={onIncrease}
              aria-label={`Add one more ${dish.name}`}
              className="w-8 h-full inline-flex items-center justify-center text-accent hover:bg-accent/10 rounded-r-lg disabled:opacity-40"
            >
              <Plus className="h-3.5 w-3.5" />
            </button>
          </div>
        ) : (
          <button
            type="button"
            disabled={!canAdd || mutating}
            onClick={onAdd}
            className={`h-9 px-5 rounded-lg text-xs font-bold uppercase tracking-wide border transition-colors duration-150 ${
              canAdd
                ? 'border-border-strong bg-surface text-accent hover:bg-accent hover:text-accent-ink hover:border-accent shadow-xs'
                : 'border-border bg-surface-muted text-ink-muted cursor-not-allowed'
            }`}
          >
            {canAdd ? 'Add' : 'Unavailable'}
          </button>
        )}
        {!canAdd && disabledReason && (
          <span className="text-[10px] text-ink-muted text-right max-w-[110px] leading-tight">
            {disabledReason}
          </span>
        )}
      </div>
    </article>
  )
}
