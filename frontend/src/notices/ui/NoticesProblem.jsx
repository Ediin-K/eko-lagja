import { useTranslation } from 'react-i18next'
import { cx } from '../../common/cx'
import Icon from '../../common/icons/Icon'
import styles from '../Notices.module.css'

export default function NoticesProblem({ message, onRetry, children }) {
  const { t } = useTranslation('notices')
  return (
    <div className={cx(styles.card, styles.message)} role="alert">
      <span className={cx(styles.messageIcon, styles.errorIcon)}>
        <Icon name="error" />
      </span>
      <p className={styles.messageText}>{message}</p>
      {onRetry && (
        <button type="button" className={styles.outline} onClick={onRetry}>
          {t('list.retry')}
        </button>
      )}
      {children}
    </div>
  )
}
