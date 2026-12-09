import { useId } from 'react'
import { useTranslation } from 'react-i18next'
import { cx } from '../../common/cx'
import styles from './ReportProblem.module.css'

export default function ReportSteps({ shown = false }) {
  const { t } = useTranslation('complaints')
  const headingId = useId()
  const steps = [
    { title: t('status.RECEIVED'), text: t('report.steps.received') },
    { title: t('status.IN_PROGRESS'), text: t('report.steps.inProgress') },
    {
      title: t('report.steps.doneTitle', { resolved: t('status.RESOLVED'), rejected: t('status.REJECTED') }),
      text: t('report.steps.done'),
    },
  ]

  return (
    <aside className={cx(styles.steps, shown && styles.stepsShown, 'rise')} style={{ '--delay': 3 }} aria-labelledby={headingId}>
      <h2 id={headingId} className={styles.stepsTitle}>
        {t('report.steps.title')}
      </h2>
      <ol className={styles.stepList}>
        {steps.map((step) => (
          <li key={step.title} className={styles.step}>
            <span className={styles.stepName}>{step.title}</span>
            <span className={styles.stepText}>{step.text}</span>
          </li>
        ))}
      </ol>
    </aside>
  )
}
