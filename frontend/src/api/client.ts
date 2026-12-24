const TOKEN_KEY = 'twiggy-token'
const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/+$/, '')

export class ApiError extends Error {
  status: number
  detail?: string

  constructor(message: string, status: number, detail?: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.detail = detail
  }
}

type UnauthorizedHandler = () => void
let onUnauthorized: UnauthorizedHandler | null = null

export function setUnauthorizedHandler(handler: UnauthorizedHandler | null) {
  onUnauthorized = handler
}

export function getStoredToken(): string | null {
  try {
    return localStorage.getItem(TOKEN_KEY)
  } catch {
    return null
  }
}

export function setStoredToken(token: string | null) {
  try {
    if (token) {
      localStorage.setItem(TOKEN_KEY, token)
    } else {
      localStorage.removeItem(TOKEN_KEY)
    }
  } catch {
    // ignore storage errors
  }
}

interface RequestOptions extends RequestInit {
  auth?: boolean
  params?: Record<string, string | number | boolean | undefined | null>
}

export async function apiRequest<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const { auth = true, params, headers: customHeaders, body, ...rest } = options

  let url = `${API_BASE_URL}${path.startsWith('/') ? path : `/${path}`}`
  if (params) {
    const search = new URLSearchParams()
    Object.entries(params).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== '') {
        search.set(key, String(value))
      }
    })
    const query = search.toString()
    if (query) {
      url = `${url}?${query}`
    }
  }

  const headers = new Headers(customHeaders)
  if (body !== undefined && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json')
  }
  headers.set('Accept', 'application/json')

  if (auth) {
    const token = getStoredToken()
    if (token) {
      headers.set('Authorization', `Bearer ${token}`)
    }
  }

  let response: Response
  try {
    response = await fetch(url, {
      ...rest,
      headers,
      body,
    })
  } catch {
    throw new ApiError(
      'Unable to reach the server. Please make sure the backend is running.',
      0
    )
  }

  const contentType = response.headers.get('content-type') || ''
  const isJson = contentType.includes('application/json')
  let payload: unknown = null

  if (response.status !== 204) {
    try {
      payload = isJson ? await response.json() : await response.text()
    } catch {
      payload = null
    }
  }

  if (!response.ok) {
    if (response.status === 401 && auth && onUnauthorized) {
      onUnauthorized()
    }

    const message = extractErrorMessage(payload, response.status)
    throw new ApiError(message, response.status)
  }

  return payload as T
}

function extractErrorMessage(payload: unknown, status: number): string {
  if (payload && typeof payload === 'object') {
    const record = payload as Record<string, unknown>
    for (const key of ['error', 'message', 'detail', 'reason']) {
      const value = record[key]
      if (typeof value === 'string' && value.trim()) {
        return value.trim()
      }
    }
  }
  if (typeof payload === 'string' && payload.trim() && !payload.trim().startsWith('<')) {
    return payload.trim()
  }
  switch (status) {
    case 400:
      return 'The request could not be completed. Please review your input.'
    case 401:
      return 'Your session has expired. Please sign in again.'
    case 403:
      return 'You do not have permission to perform this action.'
    case 404:
      return 'The requested item was not found.'
    case 409:
      return 'This action conflicts with the latest state. Please refresh and try again.'
    case 502:
    case 503:
      return 'The service is temporarily unavailable. Please try again shortly.'
    default:
      return `Request failed with status ${status}.`
  }
}
