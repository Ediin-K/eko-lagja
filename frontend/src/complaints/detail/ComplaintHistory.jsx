import { useTranslation } from 'react-i18next'
import { cx } from '../../common/cx'
import { formatDate, formatTime } from '../../common/format'
import StatusBadge from '../ui/StatusBadge'
import styles from './ComplaintDetail.module.css'

const CLOSED = ['RESOLVED', 'REJECTED']

export default function ComplaintHistory({ complaint }) {
  const { t, i18n } = useTranslation('complaints')
  const language = i18n.resolvedLanguage
  const entries = [
    { key: 'sent', status: 'RECEIVED', at: complaint.submittedAt, text: t('detail.historySent') },
    ...complaint.statusChanges.map((change, index) => ({
      key: index,
      status: change.toStatus,
      at: change.changedAt,
      note: change.note,
      reopened: CLOSED.includes(change.fromStatus),
    })),
  ]
  const last = entries.length - 1

  return (
    <ol className={styles.timeline}>
      {entries.map((entry, index) => (
        <li
          key={entry.key}
          className={cx(
            styles.event,
            index === last && styles.latest,
            entry.status === 'REJECTED' && styles.rejectedEvent,
          )}
          aria-current={index === last ? 'step' : undefined}
        >
          <span className={styles.marker} aria-hidden="true" />
          <div className={styles.eventBody}>
            <p className={styles.eventTitle}>
              {entry.reopened && <span className={styles.reopened}>{t('detail.reopened')}</span>}
              <StatusBadge status={entry.status} />
            </p>
            <p className={styles.eventTime}>
              <time dateTime={entry.at}>
                {t('detail.at', { date: formatDate(entry.at, language), time: formatTime(entry.at, language) })}
              </time>
            </p>
            {entry.text && <p className={styles.eventText}>{entry.text}</p>}
            {entry.note && (
              <div className={styles.note}>
                <p className={styles.noteLabel}>{t('detail.note')}</p>
                <p className={styles.noteText}>{entry.note}</p>
              </div>
            )}
          </div>
        </li>
      ))}
    </ol>
  )
}
