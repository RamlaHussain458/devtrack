import { NavLink, Outlet } from 'react-router'
import { useAuth } from '../auth/AuthContext'

const links = [['/', 'Today'], ['/projects', 'Projects'], ['/learning', 'Learning']]

export default function Layout() {
  const { session, logout } = useAuth()

  return (
    <div className="min-h-screen md:flex">
      <aside className="border-b border-line bg-panel p-4 md:flex md:w-56 md:flex-col md:border-b-0 md:border-r">
        <p className="mb-4 text-xl font-bold">DevTrack</p>
        <nav aria-label="Main" className="flex gap-1 md:flex-col">
          {links.map(([to, label]) => (
            <NavLink
              key={to}
              to={to}
              end
              className={({ isActive }) =>
                `rounded-lg px-3 py-2 font-medium ${isActive ? 'bg-bg text-accent' : 'text-muted'}`}
            >
              {label}
            </NavLink>
          ))}
        </nav>
        <div className="mt-4 text-sm md:mt-auto">
          <p className="truncate text-muted">{session?.email}</p>
          <button onClick={logout} className="mt-1 text-accent underline">
            Sign out
          </button>
        </div>
      </aside>
      <main className="mx-auto w-full max-w-4xl p-5 md:p-10">
        <Outlet />
      </main>
    </div>
  )
}