import type { ReactNode } from 'react'
import type { DishType } from '../../api/types'

type Tone = 'neutral' | 'accent' | 'success' | 'warning' | 'danger' | 'info'

const toneClasses: Record<Tone, string> = {
  neutral: 'bg-surface-muted text-ink-secondary border-border',
  accent: 'bg-accent-soft text-accent border-transparent',
  success: 'bg-success-soft text-success border-transparent',
  warning: 'bg-warning-soft text-warning border-transparent',
  danger: 'bg-danger-soft text-danger border-transparent',
  info: 'bg-info-soft text-info border-transparent',
}

export function Badge({
  children,
  tone = 'neutral',
  className = '',
}: {
  children: ReactNode
  tone?: Tone
  className?: string
}) {
  return (
    <span
      className={`inline-flex items-center gap-1 px-2 py-0.5 text-[11px] font-semibold rounded-md border leading-tight whitespace-nowrap ${toneClasses[tone]} ${className}`}
    >
      {children}
    </span>
  )
}

/**
 * Standard Indian food-delivery dietary mark:
 * green square + dot (veg), amber square + dot (egg), red square + triangle (non-veg).
 */
export function DietIndicator({
  dishType,
  showLabel = false,
}: {
  dishType: DishType | string
  showLabel?: boolean
}) {
  const normalized = dishType.toUpperCase()
  const isVeg = normalized === 'VEG'
  const isEgg = normalized === 'EGG' || normalized === 'EGGETARIAN'

  const colorClass = isVeg
    ? 'border-veg text-veg'
    : isEgg
    ? 'border-egg text-egg'
    : 'border-nonveg text-nonveg'

  const fillClass = isVeg ? 'bg-veg' : isEgg ? 'bg-egg' : 'bg-nonveg'
  const label = isVeg ? 'Veg' : isEgg ? 'Egg' : 'Non-veg'

  return (
    <span className="inline-flex items-center gap-1.5" title={label}>
      <span
        className={`inline-flex items-center justify-center w-3.5 h-3.5 rounded-[3px] border-[1.5px] shrink-0 ${colorClass}`}
        aria-hidden="true"
      >
        {isVeg || isEgg ? (
          <span className={`w-1.5 h-1.5 rounded-full ${fillClass}`} />
        ) : (
          <span
            className="w-0 h-0 border-l-[3.5px] border-r-[3.5px] border-b-[6px] border-l-transparent border-r-transparent border-b-current"
          />
        )}
      </span>
      {showLabel && <span className="text-[11px] font-medium text-ink-secondary">{label}</span>}
    </span>
  )
}
