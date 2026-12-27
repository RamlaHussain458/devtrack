export const UNAUTHORIZED_EVENT = 'devtrack:unauthorized'

// The access token lives only in memory. It disappears when the tab reloads or closes,
// and the httpOnly refresh cookie then brings the session back.
let current = null

export const getSession = () => current
export const setSession = (session) => {
  current = session
}
export const clearSession = () => {
  current = null
}