import { useEffect, useId, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import { cx } from '../../common/cx'
import Icon from '../../common/icons/Icon'
import ComplaintProgress from '../home/ComplaintProgress'
import styles from './ReportProblem.module.css'

export default function ReportSent({ id, failedPhotos = 0, onAnother }) {
  const { t } = useTranslation('complaints')
  const headingRef = useRef(null)
  const headingId = useId()
  const [complaint] = useState(() => ({
    status: 'RECEIVED',
    submittedAt: new Date().toISOString(),
    statusChanges: [],
  }))

  useEffect(() => {
    headingRef.current?.focus()
  }, [])

  return (
    <section className={cx(styles.card, styles.sent, 'module-complaints', 'rise')} aria-labelledby={headingId}>
      <span className={styles.sentIcon}>
        <Icon name="check" size={30} />
      </span>
      <h2 ref={headingRef} id={headingId} className={styles.sentTitle} tabIndex={-1}>
        {t('report.sent.title')}
      </h2>
      <p className={styles.sentNumber}>{t('report.sent.number', { id })}</p>
      <div className={styles.track}>
        <ComplaintProgress complaint={complaint} />
      </div>
      {failedPhotos > 0 && (
        <p role="alert" className={styles.formProblem}>
          <Icon name="error" />
          <span>{t('report.sent.photosFailed', { count: failedPhotos })}</span>
        </p>
      )}
      <p className={styles.sentNext}>{t('report.sent.next')}</p>
      <div className={styles.actions}>
        <Link to={`/complaints/${id}`} className={cx(styles.button, styles.solid)}>
          {t('report.sent.view')}
        </Link>
        <button type="button" className={cx(styles.button, styles.outline)} onClick={onAnother}>
          {t('report.sent.another')}
        </button>
      </div>
    </section>
  )
}
