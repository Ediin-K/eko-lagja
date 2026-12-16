import { useCallback, useEffect, useId, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import { currentUser } from '../api/client'
import { cx } from '../common/cx'
import { formatDate, formatNumber } from '../common/format'
import Icon from '../common/icons/Icon'
import PageBand from '../common/layout/PageBand'
import { createPoll, listPolls, loadPollResults, voteInPoll } from './pollsApi'
import styles from './PollsPage.module.css'

function PollForm({ onCreated }) {
  const { t } = useTranslation('polls')
  const [options, setOptions] = useState(['', ''])
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [question, setQuestion] = useState('')
  const [description, setDescription] = useState('')
  const [startDate, setStartDate] = useState('')
  const [endDate, setEndDate] = useState('')
  const [anonymous, setAnonymous] = useState(true)
  const id = useId()

  async function submit(event) {
    event.preventDefault()
    setError('')
    setSaving(true)
    try {
      await createPoll({ question, description, startDate, endDate, anonymous, options })
      setQuestion('')
      setDescription('')
      setStartDate('')
      setEndDate('')
      setOptions(['', ''])
      setAnonymous(true)
      await onCreated()
    } catch (problem) {
      setError(problem.status === 403 ? 'forbidden' : 'invalid')
    } finally {
      setSaving(false)
    }
  }

  return (
    <form className={styles.form} onSubmit={submit} aria-labelledby={`${id}-title`}>
      <h2 id={`${id}-title`} className={styles.subheading}>{t('create.title')}</h2>
      <label className={styles.label} htmlFor={`${id}-question`}>{t('create.question')}</label>
      <input id={`${id}-question`} className={styles.input} required maxLength={255} value={question} onChange={(e) => setQuestion(e.target.value)} />
      <label className={styles.label} htmlFor={`${id}-description`}>{t('create.description')}</label>
      <textarea id={`${id}-description`} className={styles.input} rows="2" maxLength={255} value={description} onChange={(e) => setDescription(e.target.value)} />
      <label className={styles.checkLabel}>
        <input type="checkbox" checked={anonymous} onChange={(e) => setAnonymous(e.target.checked)} />
        {t('create.anonymous')}
      </label>
      <div className={styles.dates}>
        <label className={styles.label}>{t('create.starts')}<input className={styles.input} type="datetime-local" required value={startDate} onChange={(e) => setStartDate(e.target.value)} /></label>
        <label className={styles.label}>{t('create.ends')}<input className={styles.input} type="datetime-local" required value={endDate} onChange={(e) => setEndDate(e.target.value)} /></label>
      </div>
      <fieldset className={styles.optionForm}>
        <legend className={styles.label}>{t('create.options')}</legend>
        {options.map((option, index) => (
          <label className={styles.label} key={index}>{t('create.option', { number: index + 1 })}
            <input className={styles.input} required maxLength={255} value={option} onChange={(e) => setOptions((current) => current.map((value, i) => i === index ? e.target.value : value))} />
          </label>
        ))}
        <button type="button" className={styles.outline} onClick={() => setOptions((current) => [...current, ''])}>{t('create.addOption')}</button>
      </fieldset>
      {error && <p role="alert" className={styles.error}>{t(`errors.${error}`)}</p>}
      <button className={styles.primary} type="submit" disabled={saving}>{saving ? t('create.saving') : t('create.submit')}</button>
    </form>
  )
}

function PollItem({ poll, onRefresh }) {
  const { t, i18n } = useTranslation('polls')
  const [choice, setChoice] = useState('')
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState('')
  const [results, setResults] = useState(null)
  const closed = poll.closed
  const canVote = poll.open
  const state = closed ? 'closed' : canVote ? 'open' : 'upcoming'
  const group = useId()

  async function submitVote() {
    if (choice === '') return
    setBusy(true)
    setMessage('')
    try {
      await voteInPoll(poll.id, Number(choice))
      setMessage('voted')
      await onRefresh()
    } catch (error) {
      setMessage(error.status === 403 ? 'forbidden' : error.status === 409 ? 'conflict' : 'failed')
    } finally {
      setBusy(false)
    }
  }

  async function showResults() {
    setBusy(true)
    setMessage('')
    try {
      setResults(await loadPollResults(poll.id))
    } catch (error) {
      setMessage(error.status === 409 ? 'resultsPending' : 'failed')
    } finally {
      setBusy(false)
    }
  }

  const shown = results ?? poll
  return (
    <article className={styles.poll}>
      <div className={styles.pollHead}>
        <span className={cx(styles.tag, !canVote && styles.closed)}>{t(state)}</span>
        <span className={styles.date}>{t(closed ? 'ended' : canVote ? 'ends' : 'starts', { date: formatDate(closed || canVote ? poll.endDate : poll.startDate, i18n.resolvedLanguage) })}</span>
      </div>
      <h2 className={styles.question}>{poll.question}</h2>
      {poll.description && <p className={styles.description}>{poll.description}</p>}
      <fieldset className={styles.choices} disabled={!canVote || busy}>
        <legend className="sr-only">{t('chooseOption', { question: poll.question })}</legend>
        {shown.options.map((option, index) => (
          <label className={styles.choice} key={`${index}-${option.text}`}>
            {!closed && <input type="radio" name={group} value={index} checked={choice === String(index)} onChange={() => setChoice(String(index))} />}
            <span>{option.text}</span>
            {closed && Number.isInteger(option.voteCount) && <strong>{t('votes', { count: formatNumber(option.voteCount, i18n.resolvedLanguage) })}</strong>}
          </label>
        ))}
      </fieldset>
      {message && <p role={message === 'voted' ? 'status' : 'alert'} className={message === 'voted' ? styles.success : styles.error}>{t(`messages.${message}`)}</p>}
      {closed ? (
        <button className={styles.outline} type="button" onClick={showResults} disabled={busy}>{t('results.refresh')}</button>
      ) : canVote && currentUser()?.role === 'RESIDENT' ? (
        <button className={styles.primary} type="button" onClick={submitVote} disabled={busy || choice === ''}>{t(busy ? 'voting' : 'vote')}</button>
      ) : canVote ? (
        <Link className={styles.outline} to="/login">{t('loginToVote')}</Link>
      ) : <p className={styles.notice}>{t('notStarted')}</p>}
    </article>
  )
}

export default function PollsPage() {
  const { t, i18n } = useTranslation('polls')
  const [status, setStatus] = useState('loading')
  const [polls, setPolls] = useState([])
  const [attempt, setAttempt] = useState(0)
  const official = currentUser()?.role === 'OFFICIAL'

  const refresh = useCallback(async () => {
    try {
      setPolls(await listPolls())
      setStatus('ready')
    } catch {
      setStatus('error')
    }
  }, [])

  useEffect(() => {
    let active = true
    listPolls().then((items) => {
      if (!active) return
      setPolls(items)
      setStatus('ready')
    }).catch(() => {
      if (active) setStatus('error')
    })
    return () => { active = false }
  }, [attempt, i18n.resolvedLanguage])

  return (
    <>
      <title>{t('common:pageTitle', { page: t('title') })}</title>
      <PageBand>
        <div className={cx('wrap', styles.band)}>
          <h1 className={cx(styles.heading, 'rise')} tabIndex={-1}>{t('title')}</h1>
          <p className={cx(styles.lead, 'rise')} style={{ '--delay': 1 }}><span>{t('lead')}</span></p>
        </div>
      </PageBand>
      <div className={cx('wrap', styles.content)}>
        {official && <PollForm onCreated={async () => { setStatus('loading'); await refresh() }} />}
        {status === 'loading' && <p role="status" className={styles.notice}>{t('loading')}</p>}
        {status === 'error' && <div className={styles.notice} role="alert"><p>{t('errors.load')}</p><button type="button" className={styles.outline} onClick={() => { setStatus('loading'); setAttempt((n) => n + 1) }}>{t('retry')}</button></div>}
        {status === 'ready' && polls.length === 0 && <div className={styles.notice}><Icon name="wb_sunny" /><h2 className={styles.subheading}>{t('empty.title')}</h2><p>{t('empty.body')}</p></div>}
        {status === 'ready' && polls.length > 0 && <section className={styles.list} aria-label={t('title')}>
          {polls.map((poll) => <PollItem key={poll.id} poll={poll} onRefresh={refresh} />)}
        </section>}
      </div>
    </>
  )
}
