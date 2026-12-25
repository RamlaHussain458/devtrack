import { useState } from 'react'
import TaskList from '../components/TaskList'
import { ErrorMessage, Loading } from '../components/Status'
import { useCreateProject, useProjects } from '../hooks/queries'

const filters = ['ALL', 'ACTIVE', 'PAUSED', 'DONE']
const labels = { ALL: 'All', ACTIVE: 'Active', PAUSED: 'Paused', DONE: 'Done' }

export default function Projects() {
  const projects = useProjects()
  const createProject = useCreateProject()
  const [filter, setFilter] = useState('ALL')
  const [name, setName] = useState('')

  if (projects.isPending) return <Loading />
  if (projects.error) return <ErrorMessage error={projects.error} onRetry={projects.refetch} />

  const shown = projects.data.filter((project) => filter === 'ALL' || project.status === filter)

  function handleSubmit(event) {
    event.preventDefault()
    createProject.mutate(
      { name: name.trim(), status: 'ACTIVE' },
      { onSuccess: () => setName('') },
    )
  }

  return (
    <div className="space-y-5">
      <h1 className="text-3xl font-bold">Projects</h1>

      <form onSubmit={handleSubmit} className="flex gap-2">
        <input
          value={name}
          onChange={(event) => setName(event.target.value)}
          placeholder="New project name"
          aria-label="New project name"
          maxLength={100}
          className="min-w-0 flex-1 rounded-lg border border-line bg-panel px-3 py-2"
        />
        <button
          disabled={name.trim() === '' || createProject.isPending}
          className="rounded-lg bg-accent px-4 py-2 font-medium text-panel disabled:opacity-50"
        >
          Add project
        </button>
      </form>
      {createProject.error && <p role="alert" className="text-muted">{createProject.error.message}</p>}

      <div className="flex flex-wrap gap-2">
        {filters.map((value) => (
          <button
            key={value}
            onClick={() => setFilter(value)}
            aria-pressed={filter === value}
            className={`rounded-full border px-4 py-1.5 ${filter === value ? 'border-accent text-accent' : 'border-line text-muted'}`}
          >
            {labels[value]}
          </button>
        ))}
      </div>

      {shown.length === 0 && <p className="text-muted">No projects here yet.</p>}
      {shown.map((project) => (
        <article key={project.id} className="rounded-xl border border-line bg-panel p-5">
          <h2 className="text-lg font-bold">{project.name}</h2>
          <p className="mb-3 text-sm text-muted">{labels[project.status]}</p>
          <TaskList projectId={project.id} />
        </article>
      ))}
    </div>
  )
}