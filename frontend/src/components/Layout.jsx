import { NavLink, Outlet, useSearchParams } from 'react-router-dom'
import { getHelpText, helpLanguage } from '../help/helpText'
import HelpNotificationBell from '../help/HelpNotificationBell'
import helpStyles from '../help/Help.module.css'

export default function Layout() {
  const [params] = useSearchParams()
  const language = helpLanguage(params)
  const search = language === 'en' ? '?lang=en' : ''

  return (
    <>
      <header className="header">
        <h1>Eko Lagja</h1>
        <nav>
          <NavLink to={{ pathname: '/', search }} end>Notices</NavLink>
          <NavLink to={{ pathname: '/complaints', search }}>Complaints</NavLink>
          <NavLink to={{ pathname: '/help', search }} className={helpStyles.navLink}>{getHelpText(language, 'list.title')}</NavLink>
        </nav>
        <HelpNotificationBell />
      </header>
      <main className="main">
        <Outlet />
      </main>
    </>
  )
}
