import { useCallback, useEffect, useRef, useState } from 'react'
import { Link, useLocation, useParams } from 'react-router-dom'
import { acceptHelpResponse, closeHelpPost, declineHelpResponse, getHelpPost, respondToHelpPost } from './helpApi'
import { formatHelpDate, getHelpText, useHelpLanguage } from './helpText'
import { useHelpData } from './useHelpData'
import PageBand from '../common/layout/PageBand'
import styles from './Help.module.css'

export default function HelpPostDetailPage() {
  const { id } = useParams()
  return <HelpPostDetail key={id} id={id} />
}

function HelpPostDetail({ id }) {
  const language = useHelpLanguage()
  const t = (key, values) => getHelpText(language, key, values)
  const numbers = new Intl.NumberFormat(language)
  const { search, state } = useLocation()
  const heading = useRef(null)
  const closeButton = useRef(null)
  const load = useCallback((signal) => getHelpPost(id, signal), [id])
  const { data: post, error, loading, reload } = useHelpData(load)
  const [message, setMessage] = useState('')
  const [messageError, setMessageError] = useState(false)
  const [actionError, setActionError] = useState(null)
  const [success, setSuccess] = useState('')
  const [busy, setBusy] = useState(false)
  const [confirmClose, setConfirmClose] = useState(false)
  const open = post?.status === 'OPEN'
  const canRespond = post && !post.ownPost && open && !post.responses.length
  const canClose = post?.ownPost && post.status !== 'CLOSED'
  const showResponses = post && (post.ownPost || post.responses.length > 0)
  const feedback = success || (post?.ownPost && state?.published ? 'form.published' : '')

  useEffect(() => {
    heading.current?.focus()
  }, [])

  async function run(action, done) {
    if (busy) return
    setBusy(true)
    setActionError(null)
    setSuccess('')
    try {
      await action()
      setSuccess(done)
      setConfirmClose(false)
      heading.current?.focus()
      reload()
    } catch (problem) {
      setActionError(problem)
      if (problem.status === 409) {
        setConfirmClose(false)
        heading.current?.focus()
        reload()
      }
    } finally {
      setBusy(false)
    }
  }

  function submitResponse(event) {
    event.preventDefault()
    const form = event.currentTarget
    const text = message.trim()
    setMessageError(!text)
    if (!text) {
      form.elements.namedItem('message').focus()
      return
    }
    run(async () => {
      await respondToHelpPost(id, text)
      setMessage('')
    }, 'detail.responded')
  }

  return (
    <section className={styles.page} lang={language} aria-labelledby="help-detail-heading">
      <title>{post?.title ?? t('detail.title')}</title>
      <PageBand>
        <div className={'wrap ' + styles.band}>
          <div className={styles.bandText}>
            <h1 ref={heading} id="help-detail-heading" className={styles.title} tabIndex={-1}>{post?.title ?? t('detail.title')}</h1>
          </div>
        </div>
      </PageBand>
      <div className={'wrap ' + styles.content}>
      <Link to={{ pathname: '/help', search }} className={styles.button + ' ' + styles.back}>{t('actions.back')}</Link>
      {loading && <p className={styles.feedback} role="status">{t('detail.loading')}</p>}
      {(error || actionError) && (
        <div className={styles.problem} role="alert">
          <p>{t('errors.' + (error || actionError).code) || t('errors.generic')}</p>
          {error && error.status !== 403 && error.status !== 404 && (
            <button type="button" className={styles.button} onClick={reload}>{t('actions.retry')}</button>
          )}
        </div>
      )}
      {!actionError && feedback && <p className={styles.feedback} role="status">{t(feedback)}</p>}
      {post && (
        <div className={styles.detailLayout} aria-busy={busy}>
          <article className={styles.post}>
            <div className={styles.tags}>
              <span className={styles.type}>{t('types.' + post.type)}</span>
              <span className={styles.badge}>
                {t('statuses.' + post.status)}
              </span>
            </div>
            <div className={styles.metadata}>
              <span>{post.category}</span>
              <time dateTime={post.publishedAt}>{formatHelpDate(post.publishedAt, language)}</time>
            </div>
            <p className={styles.postText}>{post.description}</p>
            {canClose && (
              <div>
                <button
                  type="button"
                  ref={closeButton}
                  className={styles.button}
                  aria-expanded={confirmClose}
                  aria-controls={confirmClose ? 'confirm-help-close' : undefined}
                  disabled={busy}
                  onClick={() => setConfirmClose(!confirmClose)}
                >
                  {t('actions.close')}
                </button>
                {confirmClose && (
                  <div id="confirm-help-close" className={styles.confirm}>
                    <p>{t('detail.confirmClose')}</p>
                    <div className={styles.actions}>
                      <button type="button" className={styles.button + ' ' + styles.decision} disabled={busy}
                        onClick={() => run(() => closeHelpPost(id), 'detail.closed')}>
                        {t('actions.confirmClose')}
                      </button>
                      <button type="button" className={styles.button} disabled={busy} onClick={() => {
                        setConfirmClose(false)
                        closeButton.current?.focus()
                      }}>
                        {t('actions.cancel')}
                      </button>
                    </div>
                  </div>
                )}
              </div>
            )}
          </article>
          {showResponses && (
            <section className={styles.post + ' ' + styles.responses} aria-labelledby="help-responses">
              <h2 id="help-responses">{t(post.ownPost ? 'detail.responses' : 'detail.yourResponse')}</h2>
              {post.responses.length === 0 ? <p role="status">{t('detail.noResponses')}</p> : (
                <ul>
                  {post.responses.map((response, index) => {
                    const allowed = post.ownPost && open && response.status === 'OFFERED'
                    const number = numbers.format(index + 1)
                    return (
                      <li key={response.id} className={styles.response}>
                        <div className={styles.tags}>
                          <time dateTime={response.respondedAt} className={styles.metadata}>
                            {formatHelpDate(response.respondedAt, language)}
                          </time>
                          <span className={styles.badge}>
                            {t('responseStatuses.' + response.status)}
                          </span>
                        </div>
                        <p className={styles.responder}>{response.responderName || t('detail.unknownResponder')}</p>
                        <p className={styles.postText}>{response.message}</p>
                        {allowed && (
                          <div className={styles.actions}>
                            <button type="button" className={styles.button + ' ' + styles.decision}
                              aria-label={t('detail.acceptNamed', { number })} disabled={busy}
                              onClick={() => run(() => acceptHelpResponse(id, response.id), 'detail.accepted')}>
                              {t('actions.accept')}
                            </button>
                            <button type="button" className={styles.button}
                              aria-label={t('detail.declineNamed', { number })} disabled={busy}
                              onClick={() => run(() => declineHelpResponse(id, response.id), 'detail.declined')}>
                              {t('actions.decline')}
                            </button>
                          </div>
                        )}
                      </li>
                    )
                  })}
                </ul>
              )}
            </section>
          )}
          {canRespond && (
            <form className={styles.form} onSubmit={submitResponse} noValidate>
              <h2>{t('detail.replyTitle')}</h2>
              <div className={styles.field}>
                <label htmlFor="help-message">{t('fields.message')}</label>
                <textarea
                  name="message"
                  id="help-message"
                  required
                  rows={4}
                  value={message}
                  aria-invalid={messageError || undefined}
                  aria-describedby={messageError ? 'help-message-error help-message-privacy' : 'help-message-privacy'}
                  onChange={(event) => {
                    setMessage(event.target.value)
                    setMessageError(false)
                  }}
                />
              </div>
              <p className={styles.metadata} id="help-message-privacy">{t('detail.messagePrivacy')}</p>
              {messageError && <p className={styles.fieldError} id="help-message-error" role="alert">{t('errors.required')}</p>}
              <div className={styles.actions}>
                <button type="submit" className={styles.button + ' ' + styles.primary} disabled={busy}>
                  {t(busy ? 'actions.responding' : 'actions.respond')}
                </button>
              </div>
            </form>
          )}
        </div>
      )}
      </div>
    </section>
  )
}
