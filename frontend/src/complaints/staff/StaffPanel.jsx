import { useId } from 'react'
import { useTranslation } from 'react-i18next'
import AssignCard from './AssignCard'
import ChangeStatusCard from './ChangeStatusCard'
import InternalNotesCard from './InternalNotesCard'
import ResponseCard from './ResponseCard'
import styles from './Staff.module.css'

export default function StaffPanel({ complaint, className, onSaved }) {
  const { t } = useTranslation('complaints')
  const titleId = useId()
  return (
    <section className={`${styles.panel} ${className ?? ''}`} aria-labelledby={titleId}>
      <div className={styles.panelHead}>
        <h2 id={titleId} className={styles.panelTitle}>
          {t('staff.title')}
        </h2>
        <p className={styles.panelLead}>{t('staff.lead')}</p>
      </div>
      <ChangeStatusCard complaint={complaint} onSaved={onSaved} />
      <AssignCard complaint={complaint} onSaved={onSaved} />
      <ResponseCard complaint={complaint} onSaved={onSaved} />
      <InternalNotesCard complaint={complaint} onSaved={onSaved} />
    </section>
  )
}
