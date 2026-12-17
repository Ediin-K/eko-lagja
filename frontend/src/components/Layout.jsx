import { NavLink, Outlet } from 'react-router-dom'
import { getHelpText } from '../help/helpText'
import HelpNotificationBell from '../help/HelpNotificationBell'
import helpStyles from '../help/Help.module.css'

export default function Layout() {
  return (
    <>
      <header className="header">
        <h1>Eko Lagja</h1>
        <nav>
          <NavLink to="/" end>Notices</NavLink>
          <NavLink to="/complaints">Complaints</NavLink>
          <NavLink to="/help" className={helpStyles.navLink}>{getHelpText('sq', 'list.title')}</NavLink>
        </nav>
        <HelpNotificationBell />
      </header>
      <main className="main">
        <Outlet />
      </main>
    </>
  )
}
