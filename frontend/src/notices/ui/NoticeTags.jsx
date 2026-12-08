import { useTranslation } from 'react-i18next'
import { cx } from '../../common/cx'
import styles from '../Notices.module.css'

export default function NoticeTags({ notice, className }) {
  const { t } = useTranslation('notices')
  if (!notice.urgent && !notice.category) return null

  return (
    <p className={cx(styles.tags, className)}>
      {notice.urgent && <span className={cx(styles.tag, styles.urgent)}>{t('notice.urgent')}</span>}
      {notice.category && (
        <span className={styles.tag} lang="sq">
          {notice.category}
        </span>
      )}
    </p>
  )
}
