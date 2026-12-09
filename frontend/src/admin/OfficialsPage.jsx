import { useCallback, useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Page } from '../auth/AuthForm'
import { useSession } from '../auth/session'
import { adminApi } from './adminApi'
import OfficialForm from './OfficialForm'
import styles from './Officials.module.css'

function useOfficials(enabled) {
  const [state, setState] = useState({ status: 'loading', officials: [], departments: [] })
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    if (!enabled) return undefined
    let active = true
    Promise.all([adminApi.officials(), adminApi.departments()])
      .then(([officials, departments]) => active && setState({ status: 'ready', officials, departments }))
      .catch(() => active && setState({ status: 'error', officials: [], departments: [] }))
    return () => {
      active = false
    }
  }, [enabled, attempt])

  const reload = useCallback(() => setAttempt((count) => count + 1), [])
  return { ...state, reload }
}

function OfficialList({ officials, departments }) {
  const { t } = useTranslation('admin')
  const departmentName = (id) => departments.find((department) => department.id === id)?.name
  return (
    <section aria-labelledby="officials-count" className={styles.listSection}>
      <h2 id="officials-count" className={styles.count}>
        {t('list.count', { count: officials.length })}
      </h2>
      {officials.length === 0 && <p className={styles.empty}>{t('list.empty')}</p>}
      <ul className={styles.list}>
        {officials.map((official) => (
          <li key={official.id} className={styles.item}>
            <span className={styles.name}>{official.fullName}</span>
            <span className={styles.email}>{official.email}</span>
            <span className={styles.department} lang="sq">
              {departmentName(official.departmentId) ?? t('list.departmentNumber', { id: official.departmentId })}
            </span>
          </li>
        ))}
      </ul>
    </section>
  )
}

export default function OfficialsPage() {
  const { t } = useTranslation('admin')
  const session = useSession()
  const isAdministrator = session?.user?.role === 'ADMINISTRATOR'
  const { status, officials, departments, reload } = useOfficials(isAdministrator)
  const [created, setCreated] = useState(null)

  function handleCreated(official) {
    setCreated(official.fullName)
    reload()
  }

  if (!isAdministrator) {
    return (
      <Page title={t('title')} lead={t('lead')}>
        <p role="alert" className={styles.notice}>
          {t('notAllowed')}
        </p>
      </Page>
    )
  }

  return (
    <Page title={t('title')} lead={t('lead')}>
      <div className={styles.layout}>
        {status === 'loading' && <p role="status">{t('loading')}</p>}
        {status === 'error' && (
          <div role="alert" className={styles.notice}>
            <p>{t('loadError')}</p>
            <button type="button" className={styles.retry} onClick={reload}>
              {t('retry')}
            </button>
          </div>
        )}
        {status === 'ready' && (
          <>
            <section aria-labelledby="new-official">
              <h2 id="new-official" className={styles.heading}>
                {t('form.title')}
              </h2>
              <p role="status" className={created ? styles.done : 'sr-only'}>
                {created ? t('created', { name: created }) : ''}
              </p>
              <OfficialForm departments={departments} onCreated={handleCreated} />
            </section>
            <OfficialList officials={officials} departments={departments} />
          </>
        )}
      </div>
    </Page>
  )
}
