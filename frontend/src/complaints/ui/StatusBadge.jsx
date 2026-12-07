import { useTranslation } from 'react-i18next'
import { cx } from '../../common/cx'
import Icon from '../../common/icons/Icon'
import styles from './StatusBadge.module.css'

const LOOK = {
  RECEIVED: { icon: 'schedule', className: styles.received },
  IN_PROGRESS: { icon: 'construction', className: styles.inProgress },
  RESOLVED: { icon: 'check', className: styles.resolved },
  REJECTED: { icon: 'close', className: styles.rejected },
}

export default function StatusBadge({ status, className }) {
  const { t } = useTranslation('complaints')
  const look = LOOK[status] ?? LOOK.RECEIVED

  return (
    <span className={cx(styles.badge, look.className, className)}>
      <Icon name={look.icon} size={16} />
      {t(`status.${status}`)}
    </span>
  )
}
