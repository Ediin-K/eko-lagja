import { useEffect, useId, useRef, useState } from 'react'
import { Link, useLocation, useSearchParams } from 'react-router-dom'
import { request } from '../api/client'
import { formatHelpDate, getHelpText, helpLanguage } from './helpText'
import { useHelpData } from './useHelpData'
import styles from './HelpNotificationBell.module.css'

function loadNotifications(signal) {
  return request('/notifications', { signal })
}

function notificationPath(item) {
  return '/help/' + encodeURIComponent(item.itemId)
}

export default function HelpNotificationBell() {
  const { pathname } = useLocation()
  const [params] = useSearchParams()
  const language = helpLanguage(params)
  const t = (key, values) => getHelpText(language, 'notification.' + key, values)
  const { data, error, loading, reload } = useHelpData(loadNotifications)
  const [read, setRead] = useState([])
  const [readError, setReadError] = useState(false)
  const [open, setOpen] = useState(false)
  const trigger = useRef(null)
  const panel = useRef(null)
  const leavingPage = useRef(false)
  const panelId = useId()
  const titleId = useId()
  const items = data?.items.filter((item) => item.type === 'HELP_RESPONSE') ?? []
  const unread = items.filter((item) => !item.read && !read.includes(item.id)).length
  const number = new Intl.NumberFormat(language).format(unread)
  const search = language === 'en' ? '?lang=en' : ''

  useEffect(() => {
    window.addEventListener('focus', reload)
    return () => window.removeEventListener('focus', reload)
  }, [reload])

  function openPanel() {
    panel.current.showModal()
    setOpen(true)
    reload()
  }

  function closePanel() {
    setOpen(false)
    if (!leavingPage.current) trigger.current?.focus()
    leavingPage.current = false
  }

  function follow(event, item) {
    if (event.defaultPrevented || event.button !== 0 || event.metaKey || event.altKey || event.ctrlKey || event.shiftKey) return
    leavingPage.current = notificationPath(item) !== pathname
    panel.current.close()
    if (item.read || read.includes(item.id)) return
    request('/notifications/' + encodeURIComponent(item.id) + '/read', { method: 'POST' })
      .then(() => {
        setRead((ids) => [...ids, item.id])
        setReadError(false)
      })
      .catch(() => setReadError(true))
  }

  if (error?.status === 403 && !open) return null

  return (
    <div className={styles.bell} lang={language}>
      <button type="button" className={styles.trigger} ref={trigger} aria-haspopup="dialog"
        aria-controls={panelId} aria-expanded={open} aria-label={t('label', { number })} onClick={openPanel}>
        <span aria-hidden="true">🔔</span>
        {unread > 0 && <span className={styles.count} aria-hidden="true">{number}</span>}
      </button>
      <dialog id={panelId} ref={panel} className={styles.panel} aria-labelledby={titleId} onClose={closePanel}>
        <header className={styles.heading}>
          <h2 id={titleId}>{t('title')}</h2>
          <button type="button" className={styles.action} onClick={() => panel.current.close()}>{t('close')}</button>
        </header>
        {loading && <p role="status">{t('loading')}</p>}
        {error && (
          <div>
            <p role="alert">{t('error')}</p>
            <button type="button" className={styles.action} onClick={reload}>{t('retry')}</button>
          </div>
        )}
        {readError && <p role="alert">{t('readError')}</p>}
        {data && items.length === 0 && <p role="status">{t('empty')}</p>}
        {items.length > 0 && (
          <ul className={styles.items}>
            {items.map((item) => (
              <li key={item.id}>
                <Link to={{ pathname: notificationPath(item), search }}
                  className={styles.item} onClick={(event) => follow(event, item)}>
                  {!item.read && !read.includes(item.id) && <span className={styles.newItem}>{t('new')}</span>}
                  <span>{t('received')}</span>
                  <time dateTime={item.createdAt}>{formatHelpDate(item.createdAt, language, { withTime: true })}</time>
                </Link>
              </li>
            ))}
          </ul>
        )}
      </dialog>
    </div>
  )
}
