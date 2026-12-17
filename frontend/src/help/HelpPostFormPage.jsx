import { useEffect, useRef, useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { publishHelpPost } from './helpApi'
import { HELP_TYPES } from './helpOptions'
import { getHelpText, helpLanguage } from './helpText'
import styles from './Help.module.css'

const TEXT_FIELDS = ['title', 'category', 'description']

export default function HelpPostFormPage() {
  const [params] = useSearchParams()
  const language = helpLanguage(params)
  const t = (key) => getHelpText(language, key)
  const navigate = useNavigate()
  const active = useRef(null)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)
  const [invalid, setInvalid] = useState([])

  useEffect(() => () => active.current?.abort(), [])

  async function submit(event) {
    event.preventDefault()
    if (active.current) return
    const form = event.currentTarget
    const values = new FormData(form)
    const post = { type: values.get('type') }
    for (const field of TEXT_FIELDS) post[field] = values.get(field).trim()

    const missing = TEXT_FIELDS.filter((field) => !post[field])
    setInvalid(missing)
    setError(null)
    if (missing.length) {
      form.elements.namedItem(missing[0]).focus()
      return
    }

    const controller = new AbortController()
    active.current = controller
    setBusy(true)
    try {
      const { id } = await publishHelpPost(post, controller.signal)
      if (!controller.signal.aborted) {
        navigate({ pathname: '/help/' + id, search: params.toString() }, { replace: true, state: { published: true } })
      }
    } catch (problem) {
      if (!controller.signal.aborted) setError(problem)
    } finally {
      active.current = null
      if (!controller.signal.aborted) setBusy(false)
    }
  }

  function fieldProps(field) {
    const marked = invalid.includes(field) || error?.field === field
    return {
      id: 'help-' + field,
      name: field,
      required: true,
      'aria-invalid': marked || undefined,
      'aria-describedby': marked ? field + '-problem' : undefined,
    }
  }

  function fieldError(field) {
    if (invalid.includes(field) || error?.field === field) {
      return <span id={field + '-problem'} className={styles.fieldError} role="alert">{t('errors.required')}</span>
    }
    return null
  }

  function clearFieldError(event) {
    const field = event.target.name
    setInvalid((fields) => fields.filter((item) => item !== field))
    if (error?.field === field) setError(null)
  }

  return (
    <section className={styles.page} lang={language} aria-labelledby="help-form-heading">
      <title>{t('form.title')}</title>
      <header className={styles.heading}>
        <h1 id="help-form-heading">{t('form.title')}</h1>
      </header>
      <form className={styles.form} onSubmit={submit} onChange={clearFieldError} noValidate aria-busy={busy}>
        <div className={styles.formFields}>
          <label className={styles.field}>
            {t('fields.type')}
            <select name="type" defaultValue="REQUEST">
              {HELP_TYPES.map((type) => <option key={type} value={type}>{t('types.' + type)}</option>)}
            </select>
          </label>
          <div className={styles.field}>
            <label htmlFor="help-category">{t('fields.category')}</label>
            <input {...fieldProps('category')} />
            {fieldError('category')}
          </div>
          <div className={styles.field}>
            <label htmlFor="help-title">{t('fields.title')}</label>
            <input {...fieldProps('title')} />
            {fieldError('title')}
          </div>
          <div className={styles.field}>
            <label htmlFor="help-description">{t('fields.description')}</label>
            <textarea {...fieldProps('description')} rows={5} />
            {fieldError('description')}
          </div>
        </div>
        {error && <p className={styles.fieldError} role="alert">{t('errors.' + error.code) || t('errors.generic')}</p>}
        <div className={styles.actions}>
          <button type="submit" className={styles.button + ' ' + styles.primary} disabled={busy}>
            {t(busy ? 'actions.publishing' : 'actions.publish')}
          </button>
          <Link to={{ pathname: '/help', search: params.toString() }} className={styles.button}>{t('actions.cancel')}</Link>
        </div>
      </form>
    </section>
  )
}
