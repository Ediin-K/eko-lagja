import { useEffect, useId, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import { cx } from '../../common/cx'
import { formatNumber } from '../../common/format'
import Icon from '../../common/icons/Icon'
import ComplaintProgress from '../home/ComplaintProgress'
import StatusBadge from '../ui/StatusBadge'
import ReportSteps from './ReportSteps'
import styles from './ReportProblem.module.css'

function SummaryRow({ label, children, lang }) {
  if (!children) return null
  return (
    <div className={styles.summaryRow}>
      <dt className={styles.summaryLabel}>{label}</dt>
      <dd className={styles.summaryValue} lang={lang}>
        {children}
      </dd>
    </div>
  )
}

export default function ReportSent({ id, failedPhotos = 0, summary, onAnother }) {
  const { t, i18n } = useTranslation('complaints')
  const language = i18n.resolvedLanguage
  const headingRef = useRef(null)
  const headingId = useId()
  const summaryId = useId()
  const [complaint] = useState(() => ({
    status: 'RECEIVED',
    submittedAt: new Date().toISOString(),
    statusChanges: [],
  }))

  useEffect(() => {
    headingRef.current?.focus()
  }, [])

  const photos = summary?.photos ?? 0

  return (
    <div className={cx(styles.sentLayout, 'module-complaints')}>
      <div className={styles.sentMain}>
        <section className={cx(styles.card, styles.sentHero, 'rise')} aria-labelledby={headingId}>
          <div className={styles.sentHead}>
            <span className={styles.sentIcon}>
              <Icon name="check" size={30} />
            </span>
            <div className={styles.sentHeadText}>
              <h2 ref={headingRef} id={headingId} className={styles.sentTitle} tabIndex={-1}>
                {t('report.sent.title')}
              </h2>
              <p className={styles.sentNumber}>{t('report.sent.number', { id })}</p>
            </div>
            <StatusBadge status={complaint.status} className={styles.sentBadge} />
          </div>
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
        </section>
        {summary && (
          <section className={cx(styles.card, styles.sentSummary, 'rise')} style={{ '--delay': 1 }} aria-labelledby={summaryId}>
            <h2 id={summaryId} className={styles.stepsTitle}>
              {t('report.sent.summary')}
            </h2>
            <dl className={styles.summaryList}>
              <SummaryRow label={t('report.category')} lang="sq">
                {summary.category}
              </SummaryRow>
              <SummaryRow label={t('report.titleLabel')}>{summary.title}</SummaryRow>
              <SummaryRow label={t('report.address')}>{summary.address}</SummaryRow>
              <SummaryRow label={t('report.neighbourhood')}>{summary.neighbourhood}</SummaryRow>
              <SummaryRow label={t('report.sent.photosLabel')}>
                {photos > 0 ? t('report.sent.photos', { count: photos, number: formatNumber(photos, language) }) : null}
              </SummaryRow>
            </dl>
          </section>
        )}
      </div>
      <div className={styles.sentSide}>
        <ReportSteps shown />
        <div className={styles.actions}>
          <Link to={`/complaints/${id}`} className={cx(styles.button, styles.solid)}>
            {t('report.sent.view')}
          </Link>
          <button type="button" className={cx(styles.button, styles.outline)} onClick={onAnother}>
            {t('report.sent.another')}
          </button>
        </div>
      </div>
    </div>
  )
}
