import { useEffect, useId, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { formatDate, formatNumber } from '../../common/format'
import Icon from '../../common/icons/Icon'
import { respondToComplaint } from '../complaintsApi'
import { FormFoot, TextArea } from './StaffForm'
import { checkText, CLOSED, failureOf, LIMITS } from './staffRules'
import styles from './Staff.module.css'

export default function ResponseCard({ complaint, headingLevel: Heading = 'h3', onSaved }) {
  const { t, i18n } = useTranslation('complaints')
  const language = i18n.resolvedLanguage
  const titleId = useId()
  const headingRef = useRef(null)
  const formRef = useRef(null)
  const [text, setText] = useState('')
  const [problem, setProblem] = useState(null)
  const [formKey, setFormKey] = useState(null)
  const [done, setDone] = useState('')
  const [sending, setSending] = useState(false)
  const [focusHeading, setFocusHeading] = useState(false)
  const response = complaint.officialResponse
  const closed = CLOSED.includes(complaint.status)

  useEffect(() => {
    if (focusHeading && response) headingRef.current?.focus()
  }, [focusHeading, response])

  async function submit(event) {
    event.preventDefault()
    if (sending) return
    setDone('')
    setFormKey(null)
    const found = checkText(text, LIMITS.response)
    setProblem(found ?? null)
    if (found) {
      formRef.current?.elements.namedItem('text')?.focus()
      return
    }
    setSending(true)
    try {
      await respondToComplaint(complaint.id, text.trim())
      setDone(t('staff.response.done'))
      setText('')
      await onSaved().catch(() => {})
      setFocusHeading(true)
    } catch (error) {
      const failure = failureOf(error)
      if (failure.field === 'text') {
        setProblem(failure.reason)
        formRef.current?.elements.namedItem('text')?.focus()
      } else {
        setFormKey(failure.formKey ?? 'unknown')
      }
      if (failure.refresh) onSaved().catch(() => {})
    } finally {
      setSending(false)
    }
  }

  let body
  if (response) {
    body = (
      <p className={styles.info}>
        <Icon name="check" size={20} className={styles.infoIcon} />
        <span>{t('staff.response.given', { date: formatDate(response.respondedAt, language) })}</span>
      </p>
    )
  } else if (!closed) {
    body = <p className={styles.info}>{t('staff.response.notYet')}</p>
  } else {
    body = (
      <form ref={formRef} className={styles.form} onSubmit={submit} noValidate>
        <TextArea
          name="text"
          label={t('staff.response.label')}
          hint={t('staff.response.hint')}
          value={text}
          max={LIMITS.response}
          required
          problem={problem && t(`staff.response.errors.${problem}`, { max: formatNumber(LIMITS.response, language) })}
          rows={5}
          onChange={(value) => {
            setText(value)
            if (problem) setProblem(null)
          }}
        />
        <FormFoot sending={sending} label={t('staff.response.save')} formKey={formKey} done="" />
      </form>
    )
  }

  return (
    <section className={styles.card} aria-labelledby={titleId}>
      <Heading id={titleId} ref={headingRef} tabIndex={-1} className={styles.cardTitle}>
        {t('staff.response.title')}
      </Heading>
      {body}
      <p role="status" className="sr-only">
        {done}
      </p>
    </section>
  )
}
