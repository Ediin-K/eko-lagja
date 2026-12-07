import { lazy, Suspense } from 'react'
import { Route, Routes } from 'react-router-dom'
import AppLayout from './common/layout/AppLayout'
import PlaceholderPage from './common/layout/PlaceholderPage'
import NotificationsProvider from './common/notifications/NotificationsProvider'
import CategoriesPage from './complaints/categories/CategoriesPage'
import ComplaintDetailPage from './complaints/detail/ComplaintDetailPage'
import ComplaintsListPage from './complaints/list/ComplaintsListPage'
import ReportProblemPage from './complaints/report/ReportProblemPage'
import HomePage from './home/HomePage'
import NoticeDetailPage from './notices/detail/NoticeDetailPage'
import NoticesListPage from './notices/list/NoticesListPage'
import SettingsPage from './settings/SettingsPage'

const DevUserSwitch = import.meta.env.DEV ? lazy(() => import('./dev/DevUserSwitch')) : null

export default function App() {
  return (
    <NotificationsProvider>
      <Routes>
        <Route element={<AppLayout />}>
          <Route index element={<HomePage />} />
          <Route path="settings" element={<SettingsPage />} />
          <Route path="notices" element={<NoticesListPage />} />
          <Route path="notices/:id" element={<NoticeDetailPage />} />
          <Route path="complaints" element={<ComplaintsListPage />} />
          <Route path="complaints/new" element={<ReportProblemPage />} />
          <Route path="complaints/categories" element={<CategoriesPage />} />
          <Route path="complaints/:id" element={<ComplaintDetailPage />} />
          <Route path="polls" element={<PlaceholderPage key="polls" titleKey="common:modules.polls" />} />
          <Route path="help" element={<PlaceholderPage key="help" titleKey="common:modules.help" />} />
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
      {DevUserSwitch && (
        <Suspense fallback={null}>
          <DevUserSwitch />
        </Suspense>
      )}
    </NotificationsProvider>
  )
}
