import ProgressBar from '../components/ProgressBar'

export default function Learning({ goals, onLog }) {
  return (
    <div className="space-y-5">
      <h1 className="text-3xl font-bold">Learning</h1>
      {goals.map((g) => (
        <article key={g.id} className="rounded-xl border border-line bg-panel p-5">
          <div className="mb-3 flex items-center justify-between">
            <h2 className="text-lg font-bold">{g.name}</h2>
            <button onClick={() => onLog(g.id)}
              className="rounded-lg border border-accent px-3 py-1.5 text-accent">
              Log 1 hour
            </button>
          </div>
          <ProgressBar value={g.done} max={g.target} label={g.name} />
          <p className="mt-2 text-muted">{g.done} of {g.target} hours this week</p>
        </article>
      ))}
    </div>
  )
}