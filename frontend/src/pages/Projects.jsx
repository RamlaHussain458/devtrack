import { useState } from 'react'

export default function Projects({ projects, onToggle }) {
  const [filter, setFilter] = useState('All')
  const shown = projects.filter((p) => filter === 'All' || p.status === filter)

  return (
    <div className="space-y-5">
      <h1 className="text-3xl font-bold">Projects</h1>
      <div className="flex gap-2">
        {['All', 'Active', 'Paused'].map((name) => (
          <button key={name} onClick={() => setFilter(name)} aria-pressed={filter === name}
            className={`rounded-full border px-4 py-1.5 ${filter === name ? 'border-accent text-accent' : 'border-line text-muted'}`}>
            {name}
          </button>
        ))}
      </div>
      {shown.map((p) => (
        <article key={p.id} className="rounded-xl border border-line bg-panel p-5">
          <h2 className="text-lg font-bold">{p.name}</h2>
          <p className="mb-3 text-sm text-muted">{p.status}, built with {p.stack.join(', ')}</p>
          {p.tasks.map((t) => (
            <label key={t.id} className="flex items-center gap-3 py-1.5">
              <input type="checkbox" checked={t.done}
                onChange={() => onToggle(p.id, t.id)} className="size-4 accent-accent" />
              <span className={t.done ? 'text-muted line-through' : ''}>{t.title}</span>
            </label>
          ))}
        </article>
      ))}
    </div>
  )
}