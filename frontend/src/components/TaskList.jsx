import { useState } from 'react'
import { ErrorMessage } from './Status'
import { useCreateTask, useTasks, useUpdateTask } from '../hooks/queries'

export default function TaskList({ projectId }) {
  const tasks = useTasks(projectId)
  const createTask = useCreateTask(projectId)
  const updateTask = useUpdateTask(projectId)
  const [title, setTitle] = useState('')

  if (tasks.isPending) return <p className="text-muted">Loading tasks…</p>
  if (tasks.error) return <ErrorMessage error={tasks.error} onRetry={tasks.refetch} />

  function handleSubmit(event) {
    event.preventDefault()
    createTask.mutate(
      { title: title.trim(), completed: false },
      { onSuccess: () => setTitle('') },
    )
  }

  return (
    <div>
      {tasks.data.length === 0 && <p className="py-1.5 text-muted">No tasks yet.</p>}
      {tasks.data.map((task) => (
        <label key={task.id} className="flex items-center gap-3 py-1.5">
          <input
            type="checkbox"
            checked={task.completed}
            disabled={updateTask.isPending}
            onChange={() =>
              updateTask.mutate({
                taskId: task.id,
                task: { title: task.title, completed: !task.completed },
              })
            }
            className="size-4 accent-accent"
          />
          <span className={task.completed ? 'text-muted line-through' : ''}>{task.title}</span>
        </label>
      ))}

      <form onSubmit={handleSubmit} className="mt-3 flex gap-2">
        <input
          value={title}
          onChange={(event) => setTitle(event.target.value)}
          placeholder="Add a task"
          aria-label="New task title"
          maxLength={200}
          className="min-w-0 flex-1 rounded-lg border border-line bg-panel px-3 py-2"
        />
        <button
          disabled={title.trim() === '' || createTask.isPending}
          className="rounded-lg bg-accent px-4 py-2 font-medium text-panel disabled:opacity-50"
        >
          Add
        </button>
      </form>
      {createTask.error && <p role="alert" className="mt-2 text-muted">{createTask.error.message}</p>}
    </div>
  )
}