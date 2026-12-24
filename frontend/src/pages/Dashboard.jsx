import { Link } from 'react-router'
import ProgressBar from '../components/ProgressBar'
import { ErrorMessage, Loading } from '../components/Status'
import { useActivity, useGoals, useOpenTasks } from '../hooks/queries'

const shade = ['bg-line', 'bg-done/40', 'bg-done/70', 'bg-done']

function level(minutes) {
  if (minutes === 0) return 0
  if (minutes < 30) return 1
  if (minutes < 60) return 2
  return 3
}

export default function Dashboard() {
  const openTasks = useOpenTasks()
  const activity = useActivity(14)
  const goals = useGoals()

  const error = openTasks.error ?? activity.error ?? goals.error
  if (error) return <ErrorMessage error={error} />
  if (openTasks.isPending || activity.isPending || goals.isPending) return <Loading />

  const next = openTasks.tasks[0]

  return (
    <div className="space-y-8">
      <section>
        <h1 className="text-3xl font-bold">
          {next ? next.title : 'No open tasks in active projects'}
        </h1>
        <p className="mt-2 text-muted">
          {next ? `Your next task in ${next.projectName}. ` : ''}
          <Link to="/projects" className="text-accent underline">Open projects</Link>
        </p>
      </section>

      <section>
        <h2 className="mb-3 font-bold">Last 14 days</h2>
        <ul className="flex gap-1.5">
          {activity.data.map((day) => (
            <li
              key={day.date}
              title={`${day.date}: ${day.minutes} min`}
              aria-label={`${day.date}: ${day.minutes} minutes`}
              className={`h-8 flex-1 rounded ${shade[level(day.minutes)]}`}
            />
          ))}
        </ul>
      </section>

      <section className="rounded-xl border border-line bg-panel p-5">
        <h2 className="mb-4 font-bold">Weekly goals</h2>
        {goals.data.length === 0 && (
          <p className="text-muted">
            No learning goals yet. <Link to="/learning" className="text-accent underline">Add one</Link>
          </p>
        )}
        {goals.data.map((goal) => (
          <div key={goal.id} className="mb-4 last:mb-0">
            <p className="mb-1 flex justify-between">
              <span>{goal.name}</span>
              <span className="text-muted">
                {(goal.minutesThisWeek / 60).toFixed(1)} of {goal.weeklyTargetHours} h
              </span>
            </p>
            <ProgressBar value={goal.minutesThisWeek} max={goal.weeklyTargetHours * 60} label={goal.name} />
          </div>
        ))}
      </section>
    </div>
  )
}