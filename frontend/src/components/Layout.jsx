import { NavLink, Outlet } from 'react-router'

const links = [['/', 'Today'], ['/projects', 'Projects'], ['/learning', 'Learning']]

export default function Layout() {
  return (
    <div className="min-h-screen md:flex">
      <aside className="border-b border-line bg-panel p-4 md:w-56 md:border-b-0 md:border-r">
        <p className="mb-4 text-xl font-bold">DevTrack</p>
        <nav aria-label="Main" className="flex gap-1 md:flex-col">
          {links.map(([to, label]) => (
            <NavLink key={to} to={to} end
              className={({ isActive }) =>
                `rounded-lg px-3 py-2 font-medium ${isActive ? 'bg-bg text-accent' : 'text-muted'}`}>
              {label}
            </NavLink>
          ))}
        </nav>
      </aside>
      <main className="mx-auto w-full max-w-4xl p-5 md:p-10">
        <Outlet />
      </main>
    </div>
  )
}