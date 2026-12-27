import { useState } from 'react'
import { Navigate } from 'react-router'
import { useAuth } from '../auth/AuthContext'
import { Loading } from '../components/Status'

export default function Login() {
  const { status, login, register } = useAuth()
  const [mode, setMode] = useState('login')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState(null)
  const [pending, setPending] = useState(false)

  if (status === 'loading') return <Loading />
  if (status === 'authenticated') return <Navigate to="/" replace />

  const isLogin = mode === 'login'

  async function handleSubmit(event) {
    event.preventDefault()
    setPending(true)
    setError(null)
    try {
      await (isLogin ? login : register)({ email: email.trim(), password })
    } catch (err) {
      setError(err.message)
    } finally {
      setPending(false)
    }
  }

  function switchMode() {
    setMode(isLogin ? 'register' : 'login')
    setError(null)
  }

  return (
    <main className="grid min-h-screen place-items-center p-5">
      <div className="w-full max-w-sm rounded-xl border border-line bg-panel p-6">
        <h1 className="text-2xl font-bold">DevTrack</h1>
        <p className="mt-1 text-muted">
          {isLogin ? 'Sign in to continue' : 'Create your account'}
        </p>

        <form onSubmit={handleSubmit} className="mt-6 space-y-4">
          <label className="block">
            <span className="mb-1 block text-sm font-medium">Email</span>
            <input
              type="email"
              required
              autoComplete="email"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              className="w-full rounded-lg border border-line bg-bg px-3 py-2"
            />
          </label>

          <label className="block">
            <span className="mb-1 block text-sm font-medium">Password</span>
            <input
              type="password"
              required
              minLength={isLogin ? undefined : 8}
              maxLength={72}
              autoComplete={isLogin ? 'current-password' : 'new-password'}
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              className="w-full rounded-lg border border-line bg-bg px-3 py-2"
            />
            {!isLogin && <span className="mt-1 block text-sm text-muted">At least 8 characters.</span>}
          </label>

          {error && <p role="alert" className="text-sm">{error}</p>}

          <button
            disabled={pending}
            className="w-full rounded-lg bg-accent px-4 py-2 font-medium text-panel disabled:opacity-50"
          >
            {pending ? 'Please wait…' : isLogin ? 'Sign in' : 'Create account'}
          </button>
        </form>

        <p className="mt-4 text-sm text-muted">
          {isLogin ? 'New here? ' : 'Already have an account? '}
          <button type="button" onClick={switchMode} className="text-accent underline">
            {isLogin ? 'Create an account' : 'Sign in'}
          </button>
        </p>
      </div>
    </main>
  )
}