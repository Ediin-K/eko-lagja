import { useEffect, useId, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Link, useNavigate } from 'react-router-dom'
import { cx } from '../../common/cx'
import Icon from '../../common/icons/Icon'
import { failureOf } from '../form/noticeRules'
import { withdrawNotice } from '../noticesApi'
import shared from '../Notices.module.css'
import styles from './Manage.module.css'

export default function ManageNotice({ notice }) {
  const { t } = useTranslation('notices')
  const navigate = useNavigate()
  const titleId = useId()
  const questionId = useId()
  const confirmRef = useRef(null)
  const withdrawRef = useRef(null)
  const [asking, setAsking] = useState(false)
  const [sending, setSending] = useState(false)
  const [problem, setProblem] = useState('')

  useEffect(() => {
    if (asking) confirmRef.current?.focus()
  }, [asking])

  function cancel() {
    setAsking(false)
    setProblem('')
    requestAnimationFrame(() => withdrawRef.current?.focus())
  }

  async function withdraw() {
    if (sending) return
    setSending(true)
    setProblem('')
    try {
      await withdrawNotice(notice.id)
      navigate('/notices', { replace: true, state: { done: { action: 'withdrawn', title: notice.title } } })
    } catch (error) {
      setProblem(failureOf(error).banner ?? 'unknown')
      setSending(false)
    }
  }

  return (
    <section className={cx(shared.card, 'rise')} style={{ '--delay': 3 }} aria-labelledby={titleId}>
      <h2 id={titleId} className={shared.cardTitle}>
        {t('manage.title')}
      </h2>
      {asking ? (
        <div ref={confirmRef} className={styles.confirm} role="group" aria-labelledby={questionId} tabIndex={-1}>
          <p id={questionId} className={styles.question}>
            {t('manage.confirm')}
          </p>
          <div role="alert">
            {problem && (
              <p className={styles.problem}>
                <Icon name="error" size={18} />
                <span>{t(`form.errors.${problem}`)}</span>
              </p>
            )}
          </div>
          <div className={styles.actions}>
            <button
              type="button"
              className={cx(styles.button, styles.danger)}
              onClick={withdraw}
              aria-disabled={sending || undefined}
            >
              {sending ? t('manage.withdrawing') : t('manage.confirmYes')}
            </button>
            <button type="button" className={cx(styles.button, styles.outline)} onClick={cancel} disabled={sending}>
              {t('manage.confirmNo')}
            </button>
          </div>
        </div>
      ) : (
        <div className={styles.actions}>
          <Link to={`/notices/${notice.id}/edit`} className={cx(styles.button, styles.outline)}>
            {t('manage.edit')}
          </Link>
          <button
            ref={withdrawRef}
            type="button"
            className={cx(styles.button, styles.danger)}
            onClick={() => setAsking(true)}
          >
            {t('manage.withdraw')}
          </button>
        </div>
      )}
    </section>
  )
}
