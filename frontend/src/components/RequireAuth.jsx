import { Navigate, Outlet } from 'react-router'
import { useAuth } from '../auth/AuthContext'
import { Loading } from './Status'

export default function RequireAuth() {
  const { status } = useAuth()

  if (status === 'loading') return <Loading />
  return status === 'authenticated' ? <Outlet /> : <Navigate to="/login" replace />
}