import { useId } from 'react'
import { useTranslation } from 'react-i18next'
import { cx } from '../../common/cx'
import { formatNumber } from '../../common/format'
import Icon from '../../common/icons/Icon'
import PageBand from '../../common/layout/PageBand'
import { ComplaintItem, ListLoading } from '../list/MyComplaintsPage'
import list from '../list/MyComplaints.module.css'
import Pager from '../list/Pager'
import { FILTERS, useListPosition, usePageOfList } from '../list/useListPosition'
import { useComplaintList } from '../useComplaintsData'
import styles from './DepartmentQueue.module.css'

function countsWithAll(statusCounts) {
  const all = Object.values(statusCounts).reduce((sum, count) => sum + count, 0)
  return { ALL: all, ...statusCounts }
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
  const position = useListPosition()
  const { filter, show } = position
  const queue = useComplaintList(filter, position.page)
  const { headingRef, busy, goTo } = usePageOfList(queue, position)
  const { status, result, shownFilter, shownPage, categoryNames, problem, retry } = queue
  const countId = useId()
  const title = t('queue.title')
  const ready = status === 'ready'
  const counts = ready ? countsWithAll(result.statusCounts) : null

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
        {ready && counts.ALL === 0 && <QueueEmpty />}
        {ready && counts.ALL > 0 && (
          <>
            <StatusFilter value={filter} counts={counts} onChange={(next) => show(next, 1)} />
            <section aria-labelledby={countId} aria-busy={busy}>
              <h2 id={countId} ref={headingRef} tabIndex={-1} className={list.count} aria-live="polite">
                {t('list.count', {
                  count: result.totalItems,
                  formatted: formatNumber(result.totalItems, i18n.resolvedLanguage),
                })}
              </h2>
              {result.totalItems === 0 ? (
                <p className={styles.none}>{t('queue.noneWithStatus', { status: t(`status.${shownFilter}`) })}</p>
              ) : (
                <ul className={cx(list.list, busy && list.busy)}>
                  {result.items.map((complaint, index) => (
                    <ComplaintItem
                      key={complaint.id}
                      complaint={complaint}
                      categoryName={categoryNames[complaint.categoryId]}
                      delay={Math.min(index, 6) + 3}
                    />
                  ))}
                </ul>
              )}
              <Pager page={shownPage} totalPages={result.totalPages} busy={busy} onChange={goTo} />
            </section>
          </>
        )}
      </div>
    </>
  )
}
