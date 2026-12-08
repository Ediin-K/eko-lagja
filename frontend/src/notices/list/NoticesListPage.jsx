import { useId } from 'react'
import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import { cx } from '../../common/cx'
import { formatDate, formatNumber, formatRelative } from '../../common/format'
import Icon from '../../common/icons/Icon'
import PageBand from '../../common/layout/PageBand'
import { localDay, scopeOf } from '../noticeDisplay'
import styles from '../Notices.module.css'
import NoticeTags from '../ui/NoticeTags'
import NoticesProblem from '../ui/NoticesProblem'
import { useNoticeList } from '../useNoticesData'

function ListLoading() {
  const { t } = useTranslation('notices')
  return (
    <>
      <p role="status" className="sr-only">
        {t('list.loading')}
      </p>
      <div className={styles.list} aria-hidden="true">
        <div className={styles.skeleton} />
        <div className={styles.skeleton} />
        <div className={styles.skeleton} />
      </div>
    </>
  )
}

function ListEmpty() {
  const { t } = useTranslation('notices')
  return (
    <div className={cx(styles.card, styles.message, 'rise')}>
      <span className={styles.messageIcon}>
        <Icon name="campaign" />
      </span>
      <h2 className={styles.messageTitle}>{t('list.empty.title')}</h2>
      <p className={styles.messageText}>{t('list.empty.body')}</p>
    </div>
  )
}

function NoticeItem({ notice, resident, delay }) {
  const { t, i18n } = useTranslation('notices')
  const language = i18n.resolvedLanguage
  const scope = scopeOf(notice, resident)

  return (
    <li className={cx(styles.card, styles.item, 'rise')} style={{ '--delay': delay }}>
      <div className={styles.itemHead}>
        <NoticeTags notice={notice} />
        <span className={styles.when}>
          {t('common:byMunicipality', { when: formatRelative(notice.publishedAt, language) })}
        </span>
      </div>
      <h3 className={styles.itemTitle} lang="sq">
        <Link to={`/notices/${notice.id}`} className={styles.itemLink}>
          {notice.title}
        </Link>
      </h3>
      <p className={styles.excerpt} lang="sq">
        {notice.content}
      </p>
      <div className={styles.itemFoot}>
        <p className={styles.meta}>
          <span className={styles.metaLine}>
            <Icon name="location_on" size={17} />
            <span>{t(`notice.scope.${scope.key}`, { count: scope.count })}</span>
          </span>
          <span className={styles.metaLine}>
            <Icon name="schedule" size={17} />
            <span>{t('notice.validUntil', { date: formatDate(localDay(notice.expiresOn), language) })}</span>
          </span>
        </p>
        <Icon name="chevron_right" className={styles.chevron} />
      </div>
    </li>
  )
}

export default function NoticesListPage() {
  const { t, i18n } = useTranslation('notices')
  const { status, notices, resident, retry } = useNoticeList()
  const countId = useId()
  const title = t('list.title')

  return (
    <div className="module-notices">
      <title>{t('common:pageTitle', { page: title })}</title>
      <PageBand>
        <div className="wrap">
          <h1 className={cx(styles.title, 'rise')} tabIndex={-1}>
            {title}
          </h1>
          <p className={cx(styles.lead, 'rise')} style={{ '--delay': 1 }}>
            <span className={styles.leadText}>{t('list.lead')}</span>
          </p>
          {resident?.neighbourhood && (
            <p className={cx(styles.chip, 'rise')} style={{ '--delay': 2 }}>
              <Icon name="location_on" size={18} />
              <span>{t('list.yourNeighbourhood', { name: resident.neighbourhood })}</span>
            </p>
          )}
        </div>
      </PageBand>
      <div className={cx('wrap', styles.content)}>
        {status === 'loading' && <ListLoading />}
        {status === 'error' && <NoticesProblem message={t('list.error')} onRetry={retry} />}
        {status === 'ready' && notices.length === 0 && <ListEmpty />}
        {status === 'ready' && notices.length > 0 && (
          <section aria-labelledby={countId}>
            <h2 id={countId} className={styles.count}>
              {t('list.count', {
                count: notices.length,
                formatted: formatNumber(notices.length, i18n.resolvedLanguage),
              })}
            </h2>
            <ul className={styles.list}>
              {notices.map((notice, index) => (
                <NoticeItem key={notice.id} notice={notice} resident={resident} delay={Math.min(index, 6) + 2} />
              ))}
            </ul>
          </section>
        )}
      </div>
    </div>
  )
}
