import { afterEach, expect, test, vi } from 'vitest'
import { request } from './client'
import { clearSession, setSession } from './session'

const ok = (data) => ({ ok: true, status: 200, json: async () => data })
const failure = (status, data = {}) => ({ ok: false, status, json: async () => data })

afterEach(() => {
  vi.unstubAllGlobals()
  clearSession()
})

test('returns the parsed JSON on success', async () => {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(ok({ id: 1 })))

  expect(await request('/api/v1/projects/1')).toEqual({ id: 1 })
})

test('throws an error carrying the server message', async () => {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(failure(404, { detail: 'Project 9 not found' })))

  await expect(request('/api/v1/projects/9')).rejects.toMatchObject({
    status: 404,
    message: 'Project 9 not found',
  })
})

test('sends the token to the API but not to the auth endpoints', async () => {
  const fetchMock = vi.fn().mockResolvedValue(ok({}))
  vi.stubGlobal('fetch', fetchMock)
  setSession({ token: 'abc' })

  await request('/api/v1/projects')
  await request('/api/v1/auth/logout', { method: 'POST' })

  expect(fetchMock.mock.calls[0][1].headers.Authorization).toBe('Bearer abc')
  expect(fetchMock.mock.calls[1][1].headers.Authorization).toBeUndefined()
})

test('refreshes the token once and retries after a 401', async () => {
  const fetchMock = vi.fn()
    .mockResolvedValueOnce(failure(401))
    .mockResolvedValueOnce(ok({ token: 'new', email: 'a@b.c' }))
    .mockResolvedValueOnce(ok({ id: 1 }))
  vi.stubGlobal('fetch', fetchMock)
  setSession({ token: 'old' })

  expect(await request('/api/v1/projects/1')).toEqual({ id: 1 })
  expect(fetchMock).toHaveBeenCalledTimes(3)
  expect(fetchMock.mock.calls[2][1].headers.Authorization).toBe('Bearer new')
})