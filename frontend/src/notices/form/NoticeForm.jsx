import { useEffect, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import { formatNumber } from '../../common/format'
import Icon from '../../common/icons/Icon'
import { CheckField, DateField, ScopeField, TextField } from './fields'
import { checkNotice, failureOf, FIELDS, LIMITS, todayIso, toNoticeRequest } from './noticeRules'
import styles from './NoticeForm.module.css'

export default function NoticeForm({ initial, neighbourhoods, urgentHint, submitLabel, cancelTo, onSubmit }) {
  const { t, i18n } = useTranslation('notices')
  const [values, setValues] = useState(initial)
  const [problems, setProblems] = useState({})
  const [banner, setBanner] = useState('')
  const [sending, setSending] = useState(false)
  const [focusRequest, setFocusRequest] = useState(null)
  const formRef = useRef(null)

  useEffect(() => {
    if (focusRequest) formRef.current?.querySelector(`[name="${focusRequest.name}"]`)?.focus()
  }, [focusRequest])

  function change(name, value) {
    setValues((current) => ({ ...current, [name]: value }))
    const left = { ...problems, [name]: undefined }
    setProblems(left)
    if (!Object.values(left).some(Boolean)) setBanner('')
  }

  function problemText(name) {
    const problem = problems[name]
    if (!problem) return ''
    return t(`form.errors.${name}.${problem}`, {
      max: LIMITS[name] && formatNumber(LIMITS[name], i18n.resolvedLanguage),
      defaultValue: t('form.errors.invalid'),
    })
  }

  function show(found) {
    setProblems(found)
    setBanner(t('form.check'))
    setFocusRequest({ name: FIELDS.find((name) => found[name]) })
  }

  async function submit(event) {
    event.preventDefault()
    if (sending) return
    setBanner('')
    const found = checkNotice(values)
    if (Object.keys(found).length > 0) {
      show(found)
      return
    }
    setProblems({})
    setSending(true)
    try {
      await onSubmit(toNoticeRequest(values))
    } catch (error) {
      const failure = failureOf(error)
      if (failure.problems) show(failure.problems)
      else setBanner(t(`form.errors.${failure.banner}`))
      setSending(false)
    }
  }

  return (
    <form ref={formRef} className={styles.form} onSubmit={submit} noValidate>
      <TextField
        name="title"
        label={t('form.title')}
        hint={t('form.titleHint')}
        value={values.title}
        problem={problemText('title')}
        onChange={change}
      />
      <TextField
        name="content"
        label={t('form.content')}
        hint={t('form.contentHint')}
        rows={8}
        value={values.content}
        problem={problemText('content')}
        onChange={change}
      />
      <TextField
        name="category"
        label={t('form.category')}
        hint={t('form.categoryHint')}
        required={false}
        value={values.category}
        problem={problemText('category')}
        onChange={change}
      />
      <ScopeField
        scope={values.scope}
        neighbourhoodIds={values.neighbourhoodIds}
        neighbourhoods={neighbourhoods}
        problem={problemText('neighbourhoodIds')}
        onScope={(scope) => change('scope', scope)}
        onNeighbourhoods={(neighbourhoodIds) => change('neighbourhoodIds', neighbourhoodIds)}
      />
      <DateField
        name="expiresOn"
        label={t('form.expiresOn')}
        hint={t('form.expiresOnHint')}
        min={todayIso()}
        value={values.expiresOn}
        problem={problemText('expiresOn')}
        onChange={change}
      />
      <CheckField
        name="urgent"
        label={t('form.urgent')}
        hint={urgentHint}
        checked={values.urgent}
        onChange={change}
      />
      <div>
        <div role="alert">
          {banner && (
            <p className={styles.banner}>
              <Icon name="error" />
              <span>{banner}</span>
            </p>
          )}
        </div>
        <div className={styles.actions}>
          <button type="submit" className={styles.submit} aria-disabled={sending || undefined}>
            {sending ? t('form.sending') : submitLabel}
          </button>
          <Link to={cancelTo} className={styles.cancel}>
            {t('form.cancel')}
          </Link>
        </div>
      </div>
    </form>
  )
}
