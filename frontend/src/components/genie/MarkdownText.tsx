import type { ReactNode } from 'react'

/**
 * Lightweight, safe Markdown renderer for Genie assistant responses.
 * Renders paragraphs, bold/italic text, inline code, headings, and lists without dangerouslySetInnerHTML.
 */
export function MarkdownText({ text }: { text: string }) {
  const lines = text.replace(/\r\n/g, '\n').split('\n')
  const blocks: ReactNode[] = []
  let listItems: string[] = []
  let ordered = false

  const flushList = (key: string) => {
    if (listItems.length === 0) return
    const Tag = ordered ? 'ol' : 'ul'
    blocks.push(
      <Tag
        key={key}
        className={`my-1.5 space-y-1 pl-5 text-sm leading-relaxed ${
          ordered ? 'list-decimal' : 'list-disc'
        }`}
      >
        {listItems.map((item, idx) => (
          <li key={idx}>{renderInline(item)}</li>
        ))}
      </Tag>
    )
    listItems = []
  }

  lines.forEach((rawLine, index) => {
    const line = rawLine.trim()
    if (!line) {
      flushList(`list-${index}`)
      return
    }

    const bulletMatch = line.match(/^[-*]\s+(.*)$/)
    const orderedMatch = line.match(/^\d+\.\s+(.*)$/)

    if (bulletMatch) {
      if (listItems.length > 0 && ordered) flushList(`list-${index}`)
      ordered = false
      listItems.push(bulletMatch[1])
      return
    }

    if (orderedMatch) {
      if (listItems.length > 0 && !ordered) flushList(`list-${index}`)
      ordered = true
      listItems.push(orderedMatch[1])
      return
    }

    flushList(`list-${index}`)

    const headingMatch = line.match(/^#{1,3}\s+(.*)$/)
    if (headingMatch) {
      blocks.push(
        <p key={`h-${index}`} className="font-display font-bold text-sm text-ink mt-2.5 mb-1">
          {renderInline(headingMatch[1])}
        </p>
      )
      return
    }

    blocks.push(
      <p key={`p-${index}`} className="text-sm leading-relaxed my-1.5 first:mt-0 last:mb-0">
        {renderInline(line)}
      </p>
    )
  })

  flushList('list-end')

  return <div className="space-y-0.5 break-words">{blocks}</div>
}

function renderInline(text: string): ReactNode[] {
  const parts: ReactNode[] = []
  const tokenRegex = /(\*\*[^*]+\*\*|`[^`]+`|\*[^*]+\*)/g
  let lastIndex = 0
  let match: RegExpExecArray | null

  while ((match = tokenRegex.exec(text)) !== null) {
    if (match.index > lastIndex) {
      parts.push(text.slice(lastIndex, match.index))
    }
    const token = match[0]
    if (token.startsWith('**') && token.endsWith('**')) {
      parts.push(
        <strong key={match.index} className="font-semibold text-ink">
          {token.slice(2, -2)}
        </strong>
      )
    } else if (token.startsWith('`') && token.endsWith('`')) {
      parts.push(
        <code
          key={match.index}
          className="px-1.5 py-0.5 rounded bg-surface-muted text-xs font-mono text-ink"
        >
          {token.slice(1, -1)}
        </code>
      )
    } else if (token.startsWith('*') && token.endsWith('*')) {
      parts.push(<em key={match.index}>{token.slice(1, -1)}</em>)
    }
    lastIndex = tokenRegex.lastIndex
  }

  if (lastIndex < text.length) {
    parts.push(text.slice(lastIndex))
  }
  return parts
}
