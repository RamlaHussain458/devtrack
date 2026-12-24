import { afterEach, expect, test, vi } from 'vitest'
import { request } from './client'

afterEach(() => vi.unstubAllGlobals())

test('returns the parsed JSON on success', async () => {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
    ok: true,
    status: 200,
    json: async () => ({ id: 1 }),
  }))

  expect(await request('/api/v1/projects/1')).toEqual({ id: 1 })
})

test('throws an error carrying the server message', async () => {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
    ok: false,
    status: 404,
    json: async () => ({ detail: 'Project 9 not found' }),
  }))

  await expect(request('/api/v1/projects/9')).rejects.toMatchObject({
    status: 404,
    message: 'Project 9 not found',
  })
})