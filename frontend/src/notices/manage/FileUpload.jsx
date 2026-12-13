import { useEffect, useId, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { cx } from '../../common/cx'
import { formatNumber } from '../../common/format'
import Icon from '../../common/icons/Icon'
import { fileSize } from '../noticeDisplay'
import { uploadNoticeFile } from '../noticesApi'
import { checkFile, FILE_LIMITS, fileFailure, RETRYABLE } from './fileRules'
import styles from './Manage.module.css'

export default function FileUpload({ noticeId, onUploaded }) {
  const { t, i18n } = useTranslation('notices')
  const language = i18n.resolvedLanguage
  const hintId = useId()
  const nextKey = useRef(0)
  const inputRef = useRef(null)
  const [waiting, setWaiting] = useState([])
  const [problems, setProblems] = useState([])
  const [uploaded, setUploaded] = useState(0)
  const [sending, setSending] = useState(false)
  const [finished, setFinished] = useState(0)
  const size = formatNumber(FILE_LIMITS.maxMegabytes, language)

  useEffect(() => {
    if (finished > 0) inputRef.current?.focus()
  }, [finished])

  function choose(event) {
    const accepted = []
    const refused = []
    for (const file of event.target.files) {
      nextKey.current += 1
      const reason = checkFile(file)
      if (reason) refused.push({ key: nextKey.current, name: file.name, reason })
      else accepted.push({ key: nextKey.current, file })
    }
    event.target.value = ''
    setUploaded(0)
    setProblems(refused)
    setWaiting((current) => [...current, ...accepted])
  }

  function remove(key) {
    setWaiting((current) => current.filter((item) => item.key !== key))
    inputRef.current?.focus()
  }

  async function upload() {
    if (sending) return
    setSending(true)
    setProblems([])
    setUploaded(0)
    const failed = []
    let done = 0
    for (const item of waiting) {
      let reason
      try {
        await uploadNoticeFile(noticeId, item.file)
        done += 1
      } catch (error) {
        reason = fileFailure(error)
        failed.push({ key: item.key, name: item.file.name, reason })
      }
      if (!RETRYABLE.includes(reason)) setWaiting((current) => current.filter((other) => other.key !== item.key))
    }
    if (done > 0) await onUploaded().catch(() => {})
    setProblems(failed)
    setUploaded(done)
    setSending(false)
    setFinished((count) => count + 1)
  }

  return (
    <div className={styles.upload}>
      <h3 className={styles.heading}>{t('manage.files.label')}</h3>
      <p id={hintId} className={styles.hint}>
        {t('manage.files.hint', { size })}
      </p>
      <div role="alert">
        {problems.map((problem) => (
          <p key={problem.key} className={styles.problem}>
            <Icon name="error" size={18} />
            <span>
              {t(`manage.files.errors.${problem.reason}`, {
                name: problem.name,
                size,
                defaultValue: t('manage.files.errors.UNKNOWN', { name: problem.name }),
              })}
            </span>
          </p>
        ))}
      </div>
      <div role="status">
        {uploaded > 0 && (
          <p className={styles.done}>
            <Icon name="check" size={20} />
            <span>{t('manage.files.done', { count: uploaded })}</span>
          </p>
        )}
      </div>
      {waiting.length > 0 && (
        <ul className={styles.waiting} aria-label={t('manage.files.waiting')}>
          {waiting.map(({ key, file }) => (
            <li key={key} className={styles.waitingFile}>
              <span className={styles.waitingText}>
                <span className={styles.waitingName}>{file.name}</span>
                <span className={styles.waitingSize}>{fileSize(file.size, language, t)}</span>
              </span>
              <button
                type="button"
                className={styles.remove}
                onClick={() => remove(key)}
                disabled={sending}
                aria-label={t('manage.files.remove', { name: file.name })}
              >
                <Icon name="close" size={20} />
              </button>
            </li>
          ))}
        </ul>
      )}
      <div className={styles.actions}>
        <label className={cx(styles.button, styles.outline, styles.choose)}>
          <input
            ref={inputRef}
            type="file"
            className="sr-only"
            accept={FILE_LIMITS.types.join(',')}
            multiple
            onChange={choose}
            disabled={sending}
            aria-describedby={hintId}
          />
          <Icon name="add" size={20} />
          <span>{t('manage.files.choose')}</span>
        </label>
        {waiting.length > 0 && (
          <button
            type="button"
            className={cx(styles.button, styles.send)}
            onClick={upload}
            aria-disabled={sending || undefined}
          >
            {sending ? t('manage.files.uploading') : t('manage.files.upload', { count: waiting.length })}
          </button>
        )}
      </div>
    </div>
  )
}
