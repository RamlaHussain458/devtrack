export const initialProjects = [
  { id: 1, name: 'DevTrack', status: 'Active', stack: ['React', 'Spring Boot'],
    tasks: [
      { id: 11, title: 'Build the dashboard', done: false },
      { id: 12, title: 'Set up the repository', done: true },
    ] },
  { id: 2, name: 'Portfolio site', status: 'Paused', stack: ['React'],
    tasks: [{ id: 21, title: 'Write the About page', done: false }] },
]

export const initialGoals = [
  { id: 1, name: 'React', done: 3, target: 6 },
  { id: 2, name: 'AWS', done: 1, target: 4 },
]

// Sample hours for the last 14 days, oldest first
export const activity = [0, 1, 2, 0, 3, 1, 0, 2, 2, 0, 1, 3, 2, 1]