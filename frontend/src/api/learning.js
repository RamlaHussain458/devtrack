import { request } from './client'

export const listGoals = () => request('/api/v1/learning-goals')

export const createGoal = (goal) =>
  request('/api/v1/learning-goals', { method: 'POST', body: goal })

export const logSession = (goalId, minutes) =>
  request(`/api/v1/learning-goals/${goalId}/sessions`, { method: 'POST', body: { minutes } })

export const getActivity = (days) => request(`/api/v1/activity?days=${days}`)