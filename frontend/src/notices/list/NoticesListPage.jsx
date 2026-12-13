import { useId } from 'react'
import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import { useSession } from '../../auth/session'
import { cx } from '../../common/cx'
import { formatDate, formatNumber, formatRelative } from '../../common/format'
import Icon from '../../common/icons/Icon'
import PageBand from '../../common/layout/PageBand'
import { localDay, scopeOf } from '../noticeDisplay'
import styles from '../Notices.module.css'
import DoneMessage from '../ui/DoneMessage'
import NoticeTags from '../ui/NoticeTags'
import NoticesProblem from '../ui/NoticesProblem'
import { useDone } from '../useDone'
import { useIsOfficial, useNoticeList } from '../useNoticesData'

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

const EMPTY_BODY = { resident: 'list.empty.body', visitor: 'list.empty.bodyVisitor', official: 'list.empty.bodyOfficial' }

function ListEmpty({ audience }) {
  const { t } = useTranslation('notices')
  return (
    <div className={cx(styles.card, styles.message, 'rise')}>
      <span className={styles.messageIcon}>
        <Icon name="campaign" />
      </span>
      <h2 className={styles.messageTitle}>{t('list.empty.title')}</h2>
      <p className={styles.messageText}>{t(EMPTY_BODY[audience])}</p>
    </div>
  )
}

function NoticeItem({ notice, place, delay }) {
  const { t, i18n } = useTranslation('notices')
  const language = i18n.resolvedLanguage
  const scope = scopeOf(notice, place)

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
            <span>{t(`notice.scope.${scope.key}`, { count: scope.count, names: scope.names })}</span>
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

function useAudience() {
  const session = useSession()
  const official = useIsOfficial()
  if (official) return 'official'
  return session?.user?.neighbourhoodId ? 'resident' : 'visitor'
}

export default function NoticesListPage() {
  const { t, i18n } = useTranslation('notices')
  const audience = useAudience()
  const { status, notices, place, retry } = useNoticeList()
  const done = useDone()
  const countId = useId()
  const title = t('list.title')
  const neighbourhood = place?.names[place.neighbourhoodId]

  return (
    <div className="module-notices">
      <title>{t('common:pageTitle', { page: title })}</title>
      <PageBand>
        <div className={cx('wrap', styles.band)}>
          <div className={styles.bandText}>
            <h1 className={cx(styles.title, 'rise')} tabIndex={-1}>
              {title}
            </h1>
            <p className={cx(styles.lead, 'rise')} style={{ '--delay': 1 }}>
              <span className={styles.leadText}>{t(`list.lead.${audience}`)}</span>
            </p>
            {neighbourhood && (
              <p className={cx(styles.chip, 'rise')} style={{ '--delay': 2 }}>
                <Icon name="location_on" size={18} />
                <span>{t('list.yourNeighbourhood', { name: neighbourhood })}</span>
              </p>
            )}
          </div>
          {audience === 'official' && (
            <Link to="/notices/new" className={cx(styles.publish, 'rise')} style={{ '--delay': 2 }}>
              <Icon name="add" />
              <span>{t('list.publish')}</span>
            </Link>
          )}
        </div>
      </PageBand>
      <div className={cx('wrap', styles.content)}>
        <DoneMessage>{status === 'ready' && done?.action === 'withdrawn' && t('list.withdrawn', { title: done.title })}</DoneMessage>
        {status === 'loading' && <ListLoading />}
        {status === 'error' && <NoticesProblem message={t('list.error')} onRetry={retry} />}
        {status === 'ready' && notices.length === 0 && <ListEmpty audience={audience} />}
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
                <NoticeItem key={notice.id} notice={notice} place={place} delay={Math.min(index, 6) + 2} />
              ))}
            </ul>
          </section>
        )}
      </div>
    </div>
  )
}
