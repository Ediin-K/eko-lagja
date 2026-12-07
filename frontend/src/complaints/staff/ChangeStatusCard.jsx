import { useEffect, useId, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { cx } from '../../common/cx'
import { formatNumber } from '../../common/format'
import { changeStatus } from '../complaintsApi'
import form from '../report/ReportProblem.module.css'
import StatusBadge from '../ui/StatusBadge'
import { FormFoot, ProblemText, TextArea } from './StaffForm'
import { checkText, CLOSED, failureOf, focusControl, LIMITS, NEXT_STATUSES } from './staffRules'
import styles from './Staff.module.css'

function StatusOptions({ options, value, reopening, problem, onChange }) {
  const { t } = useTranslation('complaints')
  const id = useId()
  const problemId = `${id}-problem`
  return (
    <fieldset className={cx(form.field, problem && form.fieldInvalid)}>
      <legend className={styles.label}>{t('staff.status.choose')}</legend>
      {problem && <ProblemText id={problemId}>{t(`staff.status.errors.status.${problem}`)}</ProblemText>}
      <div className={form.options}>
        {options.map((next) => {
          return (
            <label key={next} className={cx(form.option, styles.statusOption)}>
              <input
                type="radio"
                name="status"
                value={next}
                checked={value === next}
                onChange={() => onChange(next)}
                aria-describedby={problem ? problemId : undefined}
              />
              <span className={form.radio} aria-hidden="true" />
              <span className={form.optionText}>
                <span className={form.optionName}>
                  {t(reopening ? 'staff.status.to.reopen' : `staff.status.to.${next}`)}
                </span>{' '}
                <StatusBadge status={next} className={styles.optionBadge} />
              </span>
            </label>
          )
        })}
      </div>
    </fieldset>
  )
}

export default function ChangeStatusCard({ complaint, headingLevel: Heading = 'h3', onSaved }) {
  const { t, i18n } = useTranslation('complaints')
  const titleId = useId()
  const formRef = useRef(null)
  const [target, setTarget] = useState(null)
  const [note, setNote] = useState('')
  const [problems, setProblems] = useState({})
  const [formKey, setFormKey] = useState(null)
  const [done, setDone] = useState('')
  const [sending, setSending] = useState(false)
  const [focusRequest, setFocusRequest] = useState(null)
  const options = NEXT_STATUSES[complaint.status] ?? []
  const reopening = CLOSED.includes(complaint.status)
  const chosen = options.includes(target) ? target : null

  useEffect(() => {
    if (focusRequest) focusControl(formRef.current, focusRequest.name)
  }, [focusRequest])

  function check() {
    const found = {}
    if (!chosen) found.status = 'MISSING'
    const noteProblem = checkText(note, LIMITS.note, { required: reopening })
    if (noteProblem) found.note = noteProblem === 'MISSING' ? 'REQUIRED' : noteProblem
    return found
  }

  async function submit(event) {
    event.preventDefault()
    if (sending) return
    setDone('')
    setFormKey(null)
    const found = check()
    setProblems(found)
    if (found.status || found.note) {
      setFocusRequest({ name: found.status ? 'status' : 'note' })
      return
    }
    setSending(true)
    try {
      await changeStatus(complaint.id, chosen, note.trim() || null)
      await onSaved().catch(() => {})
      setTarget(null)
      setNote('')
      setDone(t('staff.status.done', { status: t(`status.${chosen}`) }))
    } catch (error) {
      const failure = failureOf(error)
      if (failure.field === 'note' || failure.field === 'status') {
        setProblems({ [failure.field]: failure.reason })
        setFocusRequest({ name: failure.field })
      } else {
        setFormKey(failure.formKey ?? 'unknown')
      }
      if (failure.refresh) onSaved().catch(() => {})
    } finally {
      setSending(false)
    }
  }

  const noteMessage = problems.note
    && t(`staff.status.errors.note.${problems.note}`, { max: formatNumber(LIMITS.note, i18n.resolvedLanguage) })

  return (
    <section className={styles.card} aria-labelledby={titleId}>
      <Heading id={titleId} className={styles.cardTitle}>
        {t('staff.status.title')}
      </Heading>
      <p className={styles.current}>
        <span>{t('staff.status.now')}</span>
        <StatusBadge status={complaint.status} />
      </p>
      <form ref={formRef} className={styles.form} onSubmit={submit} noValidate>
        <StatusOptions
          options={options}
          value={chosen}
          reopening={reopening}
          problem={problems.status}
          onChange={(next) => {
            setTarget(next)
            setProblems((current) => ({ ...current, status: undefined }))
          }}
        />
        <TextArea
          name="note"
          label={t(reopening ? 'staff.status.noteRequired' : 'staff.status.noteOptional')}
          hint={t('staff.status.noteHint')}
          value={note}
          max={LIMITS.note}
          required={reopening}
          problem={noteMessage}
          rows={3}
          onChange={(value) => {
            setNote(value)
            if (problems.note) setProblems((current) => ({ ...current, note: undefined }))
          }}
        />
        <FormFoot sending={sending} label={t('staff.status.save')} formKey={formKey} done={done} />
      </form>
    </section>
  )
}
