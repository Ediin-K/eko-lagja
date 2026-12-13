import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import { cx } from '../common/cx'
import { formatDate, formatRelative } from '../common/format'
import Icon from '../common/icons/Icon'
import card from '../common/ui/FeedCard.module.css'
import ModuleTag from '../common/ui/ModuleTag'
import { localDay } from '../notices/noticeDisplay'
import styles from './HomeCards.module.css'

export default function NoticeCard({ notice, delay }) {
  const { t, i18n } = useTranslation('home')
  const language = i18n.resolvedLanguage

  return (
    <article className={cx(card.card, styles.linked, 'module-notices', 'rise')} style={{ '--delay': delay }}>
      <div className={card.head}>
        <div className={card.tags}>
          <ModuleTag module="notices">{t('notice.tag')}</ModuleTag>
          {notice.urgent && <span className={cx(card.tag, card.urgent)}>{t('notice.urgent')}</span>}
        </div>
        <span className={card.when}>
          {t('common:byMunicipality', { when: formatRelative(notice.publishedAt, language) })}
        </span>
      </div>
      <h3 className={card.title} lang="sq">
        <Link to={`/notices/${notice.id}`} className={styles.titleLink}>
          {notice.title}
        </Link>
      </h3>
      <p className={cx(card.text, styles.excerpt)} lang="sq">
        {notice.content}
      </p>
      <p className={styles.timebox}>
        <Icon name="schedule" size={20} />
        <span>{t('notice.validUntil', { date: formatDate(localDay(notice.expiresOn), language) })}</span>
      </p>
    </article>
  )
}
