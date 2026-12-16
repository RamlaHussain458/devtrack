import { Link } from 'react-router'
import ProgressBar from '../components/ProgressBar'
import { activity } from '../data/mockData'

const shade = ['bg-line', 'bg-done/40', 'bg-done/70', 'bg-done']

export default function Dashboard({ projects, goals }) {
  const next = projects
    .filter((p) => p.status === 'Active')
    .flatMap((p) => p.tasks.filter((t) => !t.done).map((t) => ({ ...t, project: p.name })))

  return (
    <div className="space-y-8">
      <section>
        <h1 className="text-3xl font-bold">
          {next[0] ? next[0].title : 'No open tasks in active projects'}
        </h1>
        <p className="mt-2 text-muted">
          {next[0] ? `Your next task in ${next[0].project}. ` : ''}
          <Link to="/projects" className="text-accent underline">Open projects</Link>
        </p>
      </section>

      <section>
        <h2 className="mb-3 font-bold">Last 14 days</h2>
        <ul className="flex gap-1.5">
          {activity.map((hours, i) => (
            <li key={i} title={`${hours} h`} aria-label={`Day ${i + 1}: ${hours} hours`}
              className={`h-8 flex-1 rounded ${shade[Math.min(hours, 3)]}`} />
          ))}
        </ul>
      </section>

      <section className="rounded-xl border border-line bg-panel p-5">
        <h2 className="mb-4 font-bold">Weekly goals</h2>
        {goals.map((g) => (
          <div key={g.id} className="mb-4 last:mb-0">
            <p className="mb-1 flex justify-between">
              <span>{g.name}</span>
              <span className="text-muted">{g.done} of {g.target} h</span>
            </p>
            <ProgressBar value={g.done} max={g.target} label={g.name} />
          </div>
        ))}
      </section>
    </div>
  )
}