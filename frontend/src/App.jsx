import { Route, Routes } from 'react-router-dom'
import Layout from './components/Layout'
import ComplaintsPage from './pages/ComplaintsPage'
import NoticesPage from './pages/NoticesPage'
import HelpPostListPage from './help/HelpPostListPage'
import HelpPostFormPage from './help/HelpPostFormPage'
import HelpPostDetailPage from './help/HelpPostDetailPage'
import HelpHomeCard from './help/HelpHomeCard'

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={(
          <>
            <HelpHomeCard />
            <NoticesPage />
          </>
        )} />
        <Route path="complaints" element={<ComplaintsPage />} />
        <Route path="help" element={<HelpPostListPage />} />
        <Route path="help/new" element={<HelpPostFormPage />} />
        <Route path="help/:id" element={<HelpPostDetailPage />} />
      </Route>
    </Routes>
  )
}
