import { useMutation, useQueries, useQuery, useQueryClient } from '@tanstack/react-query'
import { createProject, listProjects } from '../api/projects'
import { createTask, listTasks, updateTask } from '../api/tasks'
import { createGoal, getActivity, listGoals, logSession } from '../api/learning'

export const useProjects = () =>
  useQuery({ queryKey: ['projects'], queryFn: listProjects })

export const useTasks = (projectId) =>
  useQuery({ queryKey: ['tasks', projectId], queryFn: () => listTasks(projectId) })

export const useGoals = () =>
  useQuery({ queryKey: ['goals'], queryFn: listGoals })

export const useActivity = (days = 14) =>
  useQuery({ queryKey: ['activity', days], queryFn: () => getActivity(days) })

export function useCreateProject() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: createProject,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['projects'] }),
  })
}

export function useCreateTask(projectId) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (task) => createTask(projectId, task),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['tasks', projectId] }),
  })
}

export function useUpdateTask(projectId) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ taskId, task }) => updateTask(projectId, taskId, task),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['tasks', projectId] }),
  })
}

export function useCreateGoal() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: createGoal,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['goals'] }),
  })
}

export function useLogSession() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ goalId, minutes }) => logSession(goalId, minutes),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['goals'] })
      queryClient.invalidateQueries({ queryKey: ['activity'] })
    },
  })
}

// Open tasks of all active projects, used by the Today screen
export function useOpenTasks() {
  const projects = useProjects()
  const active = (projects.data ?? []).filter((project) => project.status === 'ACTIVE')
  const results = useQueries({
    queries: active.map((project) => ({
      queryKey: ['tasks', project.id],
      queryFn: () => listTasks(project.id),
    })),
  })

  const tasks = results.flatMap((result, index) =>
    (result.data ?? [])
      .filter((task) => !task.completed)
      .map((task) => ({ ...task, projectName: active[index].name })),
  )

  return {
    tasks,
    isPending: projects.isPending || results.some((result) => result.isPending),
    error: projects.error ?? results.find((result) => result.error)?.error ?? null,
  }
}