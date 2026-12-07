import { useId, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { formatDate, formatNumber, formatTime } from '../../common/format'
import Icon from '../../common/icons/Icon'
import { addInternalNote } from '../complaintsApi'
import { FormFoot, TextArea } from './StaffForm'
import { checkText, failureOf, LIMITS, officialName } from './staffRules'
import styles from './Staff.module.css'

export default function InternalNotesCard({ complaint, headingLevel: Heading = 'h3', onSaved }) {
  const { t, i18n } = useTranslation('complaints')
  const language = i18n.resolvedLanguage
  const titleId = useId()
  const formRef = useRef(null)
  const [text, setText] = useState('')
  const [problem, setProblem] = useState(null)
  const [formKey, setFormKey] = useState(null)
  const [done, setDone] = useState('')
  const [sending, setSending] = useState(false)
  const notes = complaint.staff.internalNotes

  async function submit(event) {
    event.preventDefault()
    if (sending) return
    setDone('')
    setFormKey(null)
    const found = checkText(text, LIMITS.internalNote)
    setProblem(found ?? null)
    if (found) {
      formRef.current?.elements.namedItem('text')?.focus()
      return
    }
    setSending(true)
    try {
      await addInternalNote(complaint.id, text.trim())
      await onSaved().catch(() => {})
      setText('')
      setDone(t('staff.notes.done'))
    } catch (error) {
      const failure = failureOf(error)
      if (failure.field === 'text') {
        setProblem(failure.reason)
        formRef.current?.elements.namedItem('text')?.focus()
      } else {
        setFormKey(failure.formKey ?? 'unknown')
      }
    } finally {
      setSending(false)
    }
  }

  return (
    <section className={`${styles.card} ${styles.private}`} aria-labelledby={titleId}>
      <div className={styles.cardHead}>
        <Heading id={titleId} className={styles.cardTitle}>
          {t('staff.notes.title')}
        </Heading>
        <span className={styles.privateTag}>
          <Icon name="lock" size={16} />
          {t('staff.notes.private')}
        </span>
      </div>
      {notes.length === 0 ? (
        <p className={styles.info}>{t('staff.notes.empty')}</p>
      ) : (
        <ol className={styles.notes}>
          {notes.map((note, index) => (
            <li key={`${note.createdAt}-${index}`} className={styles.noteItem}>
              <p className={styles.noteMeta}>
                <strong>{officialName(note.author, t)}</strong>
                <span aria-hidden="true"> · </span>
                <time dateTime={note.createdAt}>
                  {t('detail.at', { date: formatDate(note.createdAt, language), time: formatTime(note.createdAt, language) })}
                </time>
              </p>
              <p className={styles.noteBody}>{note.text}</p>
            </li>
          ))}
        </ol>
      )}
      <form ref={formRef} className={styles.form} onSubmit={submit} noValidate>
        <TextArea
          name="text"
          label={t('staff.notes.label')}
          hint={t('staff.notes.hint')}
          value={text}
          max={LIMITS.internalNote}
          required
          problem={problem && t(`staff.notes.errors.${problem}`, { max: formatNumber(LIMITS.internalNote, language) })}
          rows={3}
          onChange={(value) => {
            setText(value)
            if (problem) setProblem(null)
          }}
        />
        <FormFoot sending={sending} label={t('staff.notes.save')} formKey={formKey} done={done} secondary />
      </form>
    </section>
  )
}
