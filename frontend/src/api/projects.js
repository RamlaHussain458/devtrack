import { request } from './client'

export const listProjects = () =>
  request('/api/v1/projects?size=100').then((page) => page.items)

export const createProject = (project) =>
  request('/api/v1/projects', { method: 'POST', body: project })