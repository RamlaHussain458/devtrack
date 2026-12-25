import { useState } from 'react'
import ProgressBar from '../components/ProgressBar'
import { ErrorMessage, Loading } from '../components/Status'
import { useCreateGoal, useGoals, useLogSession } from '../hooks/queries'

export default function Learning() {
  const goals = useGoals()
  const createGoal = useCreateGoal()
  const logSession = useLogSession()
  const [name, setName] = useState('')
  const [hours, setHours] = useState(5)

  if (goals.isPending) return <Loading />
  if (goals.error) return <ErrorMessage error={goals.error} onRetry={goals.refetch} />

  function handleSubmit(event) {
    event.preventDefault()
    createGoal.mutate(
      { name: name.trim(), weeklyTargetHours: Number(hours) },
      { onSuccess: () => setName('') },
    )
  }

  return (
    <div className="space-y-5">
      <h1 className="text-3xl font-bold">Learning</h1>

      <form onSubmit={handleSubmit} className="flex flex-wrap gap-2">
        <input
          value={name}
          onChange={(event) => setName(event.target.value)}
          placeholder="New goal, for example Docker"
          aria-label="Goal name"
          maxLength={100}
          className="min-w-0 flex-1 rounded-lg border border-line bg-panel px-3 py-2"
        />
        <input
          type="number"
          min="1"
          max="80"
          value={hours}
          onChange={(event) => setHours(event.target.value)}
          aria-label="Hours per week"
          className="w-24 rounded-lg border border-line bg-panel px-3 py-2"
        />
        <button
          disabled={name.trim() === '' || createGoal.isPending}
          className="rounded-lg bg-accent px-4 py-2 font-medium text-panel disabled:opacity-50"
        >
          Add goal
        </button>
      </form>
      {createGoal.error && <p role="alert" className="text-muted">{createGoal.error.message}</p>}

      {goals.data.length === 0 && <p className="text-muted">No goals yet. Add your first one above.</p>}
      {goals.data.map((goal) => (
        <article key={goal.id} className="rounded-xl border border-line bg-panel p-5">
          <div className="mb-3 flex items-center justify-between">
            <h2 className="text-lg font-bold">{goal.name}</h2>
            <button
              onClick={() => logSession.mutate({ goalId: goal.id, minutes: 60 })}
              disabled={logSession.isPending}
              className="rounded-lg border border-accent px-3 py-1.5 text-accent disabled:opacity-50"
            >
              Log 1 hour
            </button>
          </div>
          <ProgressBar value={goal.minutesThisWeek} max={goal.weeklyTargetHours * 60} label={goal.name} />
          <p className="mt-2 text-muted">
            {(goal.minutesThisWeek / 60).toFixed(1)} of {goal.weeklyTargetHours} hours this week
          </p>
        </article>
      ))}
      {logSession.error && <p role="alert" className="text-muted">{logSession.error.message}</p>}
    </div>
  )
}