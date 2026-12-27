import { UNAUTHORIZED_EVENT, clearSession, getSession, setSession } from './session'

const API_URL = import.meta.env.VITE_API_URL ?? ''
const AUTH_PATH = '/api/v1/auth/'

export class ApiError extends Error {
  constructor(status, message) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

function send(path, { method = 'GET', body } = {}) {
  const session = getSession()
  const headers = { 'X-Requested-With': 'devtrack' }
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  // The auth endpoints use the cookie. Sending them an expired token would get the request rejected.
  if (session && !path.startsWith(AUTH_PATH)) headers.Authorization = `Bearer ${session.token}`

  return fetch(`${API_URL}${path}`, {
    method,
    headers,
    credentials: 'include',
    body: body === undefined ? undefined : JSON.stringify(body),
  })
}

async function parse(response) {
  if (!response.ok) {
    let message = `Request failed (${response.status})`
    try {
      const problem = await response.json()
      message = problem.detail ?? problem.title ?? message
    } catch {
      // the response had no JSON body
    }
    throw new ApiError(response.status, message)
  }
  return response.status === 204 ? null : response.json()
}

// Several callers can ask for a refresh at once (for example React in development mode).
// They all share one request, because each refresh token can only be used once.
let refreshing = null

export function refreshSession() {
  refreshing ??= send(`${AUTH_PATH}refresh`, { method: 'POST' })
    .then(parse)
    .then((session) => {
      setSession(session)
      return session
    })
    .finally(() => {
      refreshing = null
    })
  return refreshing
}

export async function request(path, options = {}) {
  let response = await send(path, options)

  if (response.status === 401 && getSession() && !path.startsWith(AUTH_PATH)) {
    try {
      await refreshSession()
      response = await send(path, options)
    } catch {
      clearSession()
      if (typeof window !== 'undefined') window.dispatchEvent(new Event(UNAUTHORIZED_EVENT))
    }
  }

  return parse(response)
}