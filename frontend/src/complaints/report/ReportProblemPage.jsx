import { useCallback, useEffect, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Navigate } from 'react-router-dom'
import { currentUser } from '../../api/client'
import { cx } from '../../common/cx'
import { getCurrentResident } from '../../common/data/summaries'
import Icon from '../../common/icons/Icon'
import PageBand from '../../common/layout/PageBand'
import { getComplaintCategories } from '../complaintsApi'
import ReportForm from './ReportForm'
import ReportSent from './ReportSent'
import ReportSteps from './ReportSteps'
import styles from './ReportProblem.module.css'

function useReportData(language) {
  const [state, setState] = useState({ status: 'loading' })
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    let active = true
    Promise.all([getComplaintCategories(language), getCurrentResident(language)])
      .then(([categories, resident]) => {
        if (active) setState({ status: 'ready', categories, resident })
      })
      .catch((error) => {
        if (active) setState({ status: 'error', notAllowed: error?.status === 403 })
      })
    return () => {
      active = false
    }
  }, [language, attempt])

  const retry = useCallback(() => {
    setState({ status: 'loading' })
    setAttempt((count) => count + 1)
  }, [])

  return { ...state, retry }
}

export default function ReportProblemPage() {
  const role = currentUser()?.role
  return role && role !== 'RESIDENT' ? <Navigate to="/complaints" replace /> : <ReportProblem />
}

function ReportProblem() {
  const { t, i18n } = useTranslation('complaints')
  const { status, categories, resident, notAllowed, retry } = useReportData(i18n.resolvedLanguage)
  const [sent, setSent] = useState(null)
  const [round, setRound] = useState(0)
  const headingRef = useRef(null)
  const title = t('report.title')

  useEffect(() => {
    if (round > 0) headingRef.current?.focus()
  }, [round])

  function reportAnother() {
    setSent(null)
    setRound((count) => count + 1)
  }

  return (
    <>
      <title>{t('common:pageTitle', { page: title })}</title>
      <PageBand>
        <div className="wrap">
          <h1 ref={headingRef} className={cx(styles.title, 'rise')} tabIndex={-1}>
            {title}
          </h1>
          <p className={cx(styles.lead, 'rise')} style={{ '--delay': 1 }}>
            <span className={styles.leadText}>{t('report.lead')}</span>
          </p>
        </div>
      </PageBand>
      <div className={cx('wrap', styles.content)}>
        {status === 'loading' && (
          <p role="status" className={styles.loading}>
            {t('report.loading')}
          </p>
        )}
        {status === 'error' && (
          <div className={cx(styles.card, styles.loadError)} role="alert">
            <p className={styles.formProblem}>
              <Icon name="error" />
              {t(notAllowed ? 'report.errors.NOT_ALLOWED' : 'report.loadError')}
            </p>
            {!notAllowed && (
              <button type="button" className={cx(styles.button, styles.outline)} onClick={retry}>
                {t('report.retry')}
              </button>
            )}
          </div>
        )}
        {status === 'ready' && sent == null && categories.length === 0 && (
          <p className={styles.card}>{t('report.noCategories')}</p>
        )}
        {status === 'ready' && sent == null && categories.length > 0 && (
          <div className={styles.layout}>
            <ReportForm key={round} categories={categories} resident={resident} onSent={(id, failedPhotos, summary) => setSent({ id, failedPhotos, summary })} />
            <ReportSteps />
          </div>
        )}
        {status === 'ready' && sent != null && <ReportSent id={sent.id} failedPhotos={sent.failedPhotos} summary={sent.summary} onAnother={reportAnother} />}
      </div>
    </>
  )
}
