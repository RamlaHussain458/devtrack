import { useState } from 'react'
import { Routes, Route } from 'react-router'
import Layout from './components/Layout'
import Dashboard from './pages/Dashboard'
import Projects from './pages/Projects'
import Learning from './pages/Learning'
import { initialProjects, initialGoals } from './data/mockData'

export default function App() {
  const [projects, setProjects] = useState(initialProjects)
  const [goals, setGoals] = useState(initialGoals)

  const toggleTask = (projectId, taskId) =>
    setProjects((all) => all.map((p) => p.id !== projectId ? p : {
      ...p, tasks: p.tasks.map((t) => t.id === taskId ? { ...t, done: !t.done } : t),
    }))

  const logHour = (goalId) =>
    setGoals((all) => all.map((g) => g.id === goalId ? { ...g, done: g.done + 1 } : g))

  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<Dashboard projects={projects} goals={goals} />} />
        <Route path="projects" element={<Projects projects={projects} onToggle={toggleTask} />} />
        <Route path="learning" element={<Learning goals={goals} onLog={logHour} />} />
      </Route>
    </Routes>
  )
}