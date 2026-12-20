import { useId } from 'react'
import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import { currentUser } from '../../api/client'
import { cx } from '../../common/cx'
import { formatDate, formatNumber, formatRelative } from '../../common/format'
import Icon from '../../common/icons/Icon'
import PageBand from '../../common/layout/PageBand'
import StatusBadge from '../ui/StatusBadge'
import { useComplaintList } from '../useComplaintsData'
import styles from './MyComplaints.module.css'
import Pager from './Pager'
import { useListPosition, usePageOfList } from './useListPosition'

function canReport() {
  const role = currentUser()?.role
  return !role || role === 'RESIDENT'
}

const RECENT = 6 * 24 * 60 * 60 * 1000

function sentWhen(value, language, now = new Date()) {
  return now - new Date(value) < RECENT ? formatRelative(value, language, now) : formatDate(value, language, now)
}

export function ListLoading({ label }) {
  const { t } = useTranslation('complaints')
  return (
    <>
      <p role="status" className="sr-only">
        {label ?? t('list.loading')}
      </p>
      <div className={styles.list} aria-hidden="true">
        <div className={styles.skeleton} />
        <div className={styles.skeleton} />
        <div className={styles.skeleton} />
      </div>
    </>
  )
}

function ListProblem({ problem, onRetry }) {
  const { t } = useTranslation('complaints')
  const notAllowed = problem === 'notAllowed'
  return (
    <div className={cx(styles.card, styles.message)} role="alert">
      <span className={cx(styles.messageIcon, styles.errorIcon)}>
        <Icon name="error" />
      </span>
      <p className={styles.messageText}>{t(notAllowed ? 'list.notAllowed' : 'list.error')}</p>
      {!notAllowed && (
        <button type="button" className={styles.outline} onClick={onRetry}>
          {t('list.retry')}
        </button>
      )}
      {notAllowed && currentUser()?.role === 'ADMINISTRATOR' && (
        <Link to="/complaints/categories" className={styles.outline}>
          {t('list.manageCategories')}
        </Link>
      )}
    </div>
  )
}

function ListEmpty() {
  const { t } = useTranslation('complaints')
  return (
    <div className={cx(styles.card, styles.message, 'rise')}>
      <span className={styles.messageIcon}>
        <Icon name="wb_sunny" />
      </span>
      <h2 className={styles.messageTitle}>{t('list.empty.title')}</h2>
      <p className={styles.messageText}>{t('list.empty.body')}</p>
      {canReport() && (
        <Link to="/complaints/new" className={styles.outline}>
          {t('list.report')}
        </Link>
      )}
    </div>
  )
}

export function ComplaintItem({ complaint, categoryName, delay }) {
  const { t, i18n } = useTranslation('complaints')
  const language = i18n.resolvedLanguage

  return (
    <li className={cx(styles.card, styles.item, 'rise')} style={{ '--delay': delay }}>
      <div className={styles.itemHead}>
        <StatusBadge status={complaint.status} />
        <span className={styles.when}>{t('list.sent', { when: sentWhen(complaint.submittedAt, language) })}</span>
      </div>
      <h3 className={styles.itemTitle}>
        <Link to={`/complaints/${complaint.id}`} className={styles.itemLink}>
          {complaint.title}
        </Link>
      </h3>
      <div className={styles.itemFoot}>
        <p className={styles.meta}>
          {categoryName && (
            <span className={styles.category} lang="sq">
              {categoryName}
            </span>
          )}
          <span className={styles.place}>
            <Icon name="location_on" size={17} />
            <span>{complaint.address}</span>
          </span>
        </p>
        <Icon name="chevron_right" className={styles.chevron} />
      </div>
    </li>
  )
}

export default function MyComplaintsPage() {
  const { t, i18n } = useTranslation('complaints')
  const position = useListPosition()
  const list = useComplaintList('ALL', position.page)
  const { headingRef, busy, goTo } = usePageOfList(list, { ...position, filter: 'ALL' })
  const { status, result, shownPage, categoryNames, problem, retry } = list
  const countId = useId()
  const title = t('list.title')

  return (
    <>
      <title>{t('common:pageTitle', { page: title })}</title>
      <PageBand>
        <div className={cx('wrap', styles.band)}>
          <div className={styles.bandText}>
            <h1 className={cx(styles.title, 'rise')} tabIndex={-1}>
              {title}
            </h1>
            <p className={cx(styles.lead, 'rise')} style={{ '--delay': 1 }}>
              <span className={styles.leadText}>{t('list.lead')}</span>
            </p>
          </div>
          {canReport() && (
            <Link to="/complaints/new" className={cx(styles.report, 'rise')} style={{ '--delay': 2 }}>
              <Icon name="add" />
              <span>{t('list.report')}</span>
            </Link>
          )}
        </div>
      </PageBand>
      <div className={cx('wrap', styles.content)}>
        {status === 'loading' && <ListLoading />}
        {status === 'error' && <ListProblem problem={problem} onRetry={retry} />}
        {status === 'ready' && result.totalItems === 0 && <ListEmpty />}
        {status === 'ready' && result.totalItems > 0 && (
          <section aria-labelledby={countId} aria-busy={busy}>
            <h2 id={countId} ref={headingRef} tabIndex={-1} className={styles.count}>
              {t('list.count', {
                count: result.totalItems,
                formatted: formatNumber(result.totalItems, i18n.resolvedLanguage),
              })}
            </h2>
            <ul className={cx(styles.list, busy && styles.busy)}>
              {result.items.map((complaint, index) => (
                <ComplaintItem
                  key={complaint.id}
                  complaint={complaint}
                  categoryName={categoryNames[complaint.categoryId]}
                  delay={Math.min(index, 6) + 2}
                />
              ))}
            </ul>
            <Pager page={shownPage} totalPages={result.totalPages} busy={busy} onChange={goTo} />
          </section>
        )}
      </div>
    </>
  )
}
