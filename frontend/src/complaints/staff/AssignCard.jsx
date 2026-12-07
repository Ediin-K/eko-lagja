import { useId, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { cx } from '../../common/cx'
import Icon from '../../common/icons/Icon'
import { assignOfficial } from '../complaintsApi'
import form from '../report/ReportProblem.module.css'
import { FormFoot, ProblemText } from './StaffForm'
import { describedBy, failureOf, officialName } from './staffRules'
import styles from './Staff.module.css'

export default function AssignCard({ complaint, headingLevel: Heading = 'h3', onSaved }) {
  const { t } = useTranslation('complaints')
  const titleId = useId()
  const selectId = useId()
  const hintId = `${selectId}-hint`
  const problemId = `${selectId}-problem`
  const selectRef = useRef(null)
  const officials = complaint.staff.assignableOfficials
  const assigned = complaint.assignedOfficial
  const [officialId, setOfficialId] = useState(() =>
    assigned && officials.some((official) => official.id === assigned.id) ? String(assigned.id) : '',
  )
  const [problem, setProblem] = useState(null)
  const [formKey, setFormKey] = useState(null)
  const [done, setDone] = useState('')
  const [sending, setSending] = useState(false)

  async function submit(event) {
    event.preventDefault()
    if (sending) return
    setDone('')
    setFormKey(null)
    if (!officialId) {
      setProblem('MISSING')
      selectRef.current?.focus()
      return
    }
    setProblem(null)
    setSending(true)
    const chosen = officials.find((official) => String(official.id) === officialId)
    try {
      await assignOfficial(complaint.id, Number(officialId))
      await onSaved().catch(() => {})
      setDone(t('staff.assign.done', { name: officialName(chosen, t) }))
    } catch (error) {
      const failure = failureOf(error)
      if (failure.field === 'officialId') {
        setProblem(failure.reason)
        selectRef.current?.focus()
        onSaved().catch(() => {})
      } else {
        setFormKey(failure.formKey ?? 'unknown')
      }
      if (failure.refresh) onSaved().catch(() => {})
    } finally {
      setSending(false)
    }
  }

  return (
    <section className={styles.card} aria-labelledby={titleId}>
      <Heading id={titleId} className={styles.cardTitle}>
        {t('staff.assign.title')}
      </Heading>
      <p className={styles.current}>
        <Icon name="person" size={20} className={styles.currentIcon} />
        <span>
          <span className={styles.currentLabel}>{t('staff.assign.current')}</span>{' '}
          <strong>{assigned ? officialName(assigned, t) : t('staff.assign.nobody')}</strong>
        </span>
      </p>
      {officials.length === 0 ? (
        <p className={styles.info}>{t('staff.assign.none')}</p>
      ) : (
        <form className={styles.form} onSubmit={submit} noValidate>
          <div className={cx(form.field, problem && form.fieldInvalid)}>
            <label htmlFor={selectId} className={styles.label}>
              {t('staff.assign.official')}
            </label>
            <p id={hintId} className={form.hint}>
              {t('staff.assign.hint')}
            </p>
            {problem && (
              <ProblemText id={problemId}>
                {t(`staff.assign.errors.${problem}`, { defaultValue: t('staff.errors.unknown') })}
              </ProblemText>
            )}
            <select
              ref={selectRef}
              id={selectId}
              name="officialId"
              className={cx(form.control, styles.select)}
              value={officialId}
              onChange={(event) => {
                setOfficialId(event.target.value)
                setProblem(null)
              }}
              aria-invalid={problem ? 'true' : undefined}
              aria-describedby={describedBy(problem && problemId, hintId)}
            >
              <option value="">{t('staff.assign.choose')}</option>
              {officials.map((official) => (
                <option key={official.id} value={String(official.id)}>
                  {officialName(official, t)}
                </option>
              ))}
            </select>
          </div>
          <FormFoot sending={sending} label={t('staff.assign.save')} formKey={formKey} done={done} secondary />
        </form>
      )}
    </section>
  )
}
