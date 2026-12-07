import { useId, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { cx } from '../../common/cx'
import { formatNumber } from '../../common/format'
import Icon from '../../common/icons/Icon'
import PageBand from '../../common/layout/PageBand'
import { ComplaintItem, ListLoading } from '../list/MyComplaintsPage'
import list from '../list/MyComplaints.module.css'
import { useMyComplaints } from '../useComplaintsData'
import styles from './DepartmentQueue.module.css'

const FILTERS = ['ALL', 'RECEIVED', 'IN_PROGRESS', 'RESOLVED', 'REJECTED']

function countByStatus(complaints) {
  const counts = Object.fromEntries(FILTERS.map((filter) => [filter, 0]))
  counts.ALL = complaints.length
  for (const complaint of complaints) counts[complaint.status] += 1
  return counts
}

function QueueProblem({ problem, onRetry }) {
  const { t } = useTranslation('complaints')
  const notAllowed = problem === 'notAllowed'
  return (
    <div className={cx(list.card, list.message)} role="alert">
      <span className={cx(list.messageIcon, list.errorIcon)}>
        <Icon name="error" />
      </span>
      <p className={list.messageText}>{t(notAllowed ? 'queue.notAllowed' : 'queue.error')}</p>
      {!notAllowed && (
        <button type="button" className={list.outline} onClick={onRetry}>
          {t('list.retry')}
        </button>
      )}
    </div>
  )
}

function QueueEmpty() {
  const { t } = useTranslation('complaints')
  return (
    <div className={cx(list.card, list.message, 'rise')}>
      <span className={list.messageIcon}>
        <Icon name="wb_sunny" />
      </span>
      <h2 className={list.messageTitle}>{t('queue.empty.title')}</h2>
      <p className={list.messageText}>{t('queue.empty.body')}</p>
    </div>
  )
}

function StatusFilter({ value, counts, onChange }) {
  const { t, i18n } = useTranslation('complaints')
  return (
    <div role="group" aria-label={t('queue.filter')} className={cx(styles.filters, 'rise')} style={{ '--delay': 2 }}>
      {FILTERS.map((filter) => (
        <button
          key={filter}
          type="button"
          className={styles.chip}
          aria-pressed={value === filter}
          onClick={() => onChange(filter)}
        >
          <span>{filter === 'ALL' ? t('queue.all') : t(`status.${filter}`)}</span>{' '}
          <span className={styles.chipCount}>{formatNumber(counts[filter], i18n.resolvedLanguage)}</span>
        </button>
      ))}
    </div>
  )
}

export default function DepartmentQueuePage() {
  const { t, i18n } = useTranslation('complaints')
  const { status, complaints, categoryNames, problem, retry } = useMyComplaints(i18n.resolvedLanguage)
  const [filter, setFilter] = useState('ALL')
  const countId = useId()
  const title = t('queue.title')
  const ready = status === 'ready'
  const shown = ready ? complaints.filter((complaint) => filter === 'ALL' || complaint.status === filter) : []

  return (
    <>
      <title>{t('common:pageTitle', { page: title })}</title>
      <PageBand>
        <div className={cx('wrap', list.band)}>
          <div className={list.bandText}>
            <h1 className={cx(list.title, 'rise')} tabIndex={-1}>
              {title}
            </h1>
            <p className={cx(list.lead, 'rise')} style={{ '--delay': 1 }}>
              <span className={list.leadText}>{t('queue.lead')}</span>
            </p>
          </div>
        </div>
      </PageBand>
      <div className={cx('wrap', list.content)}>
        {status === 'loading' && <ListLoading />}
        {status === 'error' && <QueueProblem problem={problem} onRetry={retry} />}
        {ready && complaints.length === 0 && <QueueEmpty />}
        {ready && complaints.length > 0 && (
          <>
            <StatusFilter value={filter} counts={countByStatus(complaints)} onChange={setFilter} />
            <section aria-labelledby={countId}>
              <h2 id={countId} className={list.count} aria-live="polite">
                {t('list.count', { count: shown.length })}
              </h2>
              {shown.length === 0 ? (
                <p className={styles.none}>{t('queue.noneWithStatus', { status: t(`status.${filter}`) })}</p>
              ) : (
                <ul className={list.list}>
                  {shown.map((complaint, index) => (
                    <ComplaintItem
                      key={complaint.id}
                      complaint={complaint}
                      categoryName={categoryNames[complaint.categoryId]}
                      delay={Math.min(index, 6) + 3}
                    />
                  ))}
                </ul>
              )}
            </section>
          </>
        )}
      </div>
    </>
  )
}
