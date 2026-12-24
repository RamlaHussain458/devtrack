import { request } from './client'

export const listTasks = (projectId) =>
  request(`/api/v1/projects/${projectId}/tasks`)

export const createTask = (projectId, task) =>
  request(`/api/v1/projects/${projectId}/tasks`, { method: 'POST', body: task })

export const updateTask = (projectId, taskId, task) =>
  request(`/api/v1/projects/${projectId}/tasks/${taskId}`, { method: 'PUT', body: task })