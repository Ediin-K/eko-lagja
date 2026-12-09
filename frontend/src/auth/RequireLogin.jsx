import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useSession } from './session'

export default function RequireLogin() {
  const session = useSession()
  const location = useLocation()
  if (!session) {
    return <Navigate to="/login" replace state={{ from: location.pathname + location.search }} />
  }
  return <Outlet />
}
