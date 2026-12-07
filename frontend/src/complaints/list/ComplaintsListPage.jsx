import { currentUser } from '../../api/client'
import DepartmentQueuePage from '../queue/DepartmentQueuePage'
import MyComplaintsPage from './MyComplaintsPage'

export default function ComplaintsListPage() {
  return currentUser()?.role === 'OFFICIAL' ? <DepartmentQueuePage /> : <MyComplaintsPage />
}
