import { Route, Routes } from 'react-router-dom'
import LoginPage from './auth/LoginPage'
import RegisterPage from './auth/RegisterPage'
import RequireLogin from './auth/RequireLogin'
import { useSession } from './auth/session'
import OfficialsPage from './admin/OfficialsPage'
import AppLayout from './common/layout/AppLayout'
import PlaceholderPage from './common/layout/PlaceholderPage'
import NotificationsProvider from './common/notifications/NotificationsProvider'
import CategoriesPage from './complaints/categories/CategoriesPage'
import ComplaintDetailPage from './complaints/detail/ComplaintDetailPage'
import ComplaintsListPage from './complaints/list/ComplaintsListPage'
import ReportProblemPage from './complaints/report/ReportProblemPage'
import HelpPostDetailPage from './help/HelpPostDetailPage'
import HelpPostFormPage from './help/HelpPostFormPage'
import HelpPostListPage from './help/HelpPostListPage'
import HomePage from './home/HomePage'
import NoticeDetailPage from './notices/detail/NoticeDetailPage'
import NoticeFormPage from './notices/form/NoticeFormPage'
import NoticesListPage from './notices/list/NoticesListPage'
import SettingsPage from './settings/SettingsPage'
import PollsPage from './polls/PollsPage'

export default function App() {
  const session = useSession()

  return (
    <NotificationsProvider key={session?.token ?? 'visitor'}>
      <Routes>
        <Route element={<AppLayout />}>
          <Route index element={<HomePage />} />
          <Route path="settings" element={<SettingsPage />} />
          <Route path="notices" element={<NoticesListPage />} />
          <Route path="notices/:id" element={<NoticeDetailPage />} />
          <Route path="login" element={<LoginPage />} />
          <Route path="register" element={<RegisterPage />} />
          <Route element={<RequireLogin />}>
            <Route path="complaints" element={<ComplaintsListPage />} />
            <Route path="complaints/new" element={<ReportProblemPage />} />
            <Route path="complaints/categories" element={<CategoriesPage />} />
            <Route path="complaints/:id" element={<ComplaintDetailPage />} />
            <Route path="notices/new" element={<NoticeFormPage key="new" />} />
            <Route path="notices/:id/edit" element={<NoticeFormPage key="edit" />} />
            <Route path="admin/officials" element={<OfficialsPage />} />
            <Route path="help" element={<HelpPostListPage />} />
            <Route path="help/new" element={<HelpPostFormPage />} />
            <Route path="help/:id" element={<HelpPostDetailPage />} />
          </Route>
          <Route path="polls" element={<PollsPage />} />
          <Route
            path="*"
            element={
              <PlaceholderPage
                key="not-found"
                titleKey="common:notFound.title"
                bodyKey="common:notFound.body"
                icon="error"
              />
            }
          />
        </Route>
      </Routes>
    </NotificationsProvider>
  )
}
