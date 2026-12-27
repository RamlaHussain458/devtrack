import { request } from './client'

export const login = (credentials) =>
  request('/api/v1/auth/login', { method: 'POST', body: credentials })

export const register = (credentials) =>
  request('/api/v1/auth/register', { method: 'POST', body: credentials })

export const logout = () => request('/api/v1/auth/logout', { method: 'POST' })