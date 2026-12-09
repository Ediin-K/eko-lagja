import { useCallback, useEffect, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { formatNumber } from '../../common/format'
import Icon from '../../common/icons/Icon'
import { fetchComplaintPhoto, listComplaintPhotos, removeComplaintPhoto, uploadComplaintPhoto } from '../complaintsApi'
import { checkPhoto, PHOTO_LIMITS, photoFailure } from '../report/photoRules'
import styles from './ComplaintDetail.module.css'

function removeFailure(error) {
  if (error?.code === 'PHOTO_NOT_ALLOWED') return error.reason
  if (error?.code === 'NOT_ALLOWED') return 'NOT_ALLOWED'
  return error?.status ? 'unknown' : 'network'
}

function usePhotos(complaintId) {
  const [state, setState] = useState({ status: 'loading', photos: [] })
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    let active = true
    const urls = []
    listComplaintPhotos(complaintId)
      .then((items) =>
        Promise.all(
          items.map((item) =>
            fetchComplaintPhoto(complaintId, item.id).then((blob) => {
              const url = URL.createObjectURL(blob)
              urls.push(url)
              return { id: item.id, url }
            }),
          ),
        ),
      )
      .then((photos) => {
        if (active) setState({ status: 'ready', photos })
      })
      .catch(() => {
        if (active) setState({ status: 'error', photos: [] })
      })
    return () => {
      active = false
      urls.forEach((url) => URL.revokeObjectURL(url))
    }
  }, [complaintId, attempt])

  const reload = useCallback(() => setAttempt((count) => count + 1), [])
  return { ...state, reload }
}

export default function ComplaintPhotos({ complaintId, canAdd }) {
  const { t, i18n } = useTranslation('complaints')
  const language = i18n.resolvedLanguage
  const { status, photos, reload } = usePhotos(complaintId)
  const [busy, setBusy] = useState(false)
  const [problem, setProblem] = useState(null)
  const full = photos.length >= PHOTO_LIMITS.max
  const [confirming, setConfirming] = useState(null)
  const [removeProblem, setRemoveProblem] = useState(null)
  const [removed, setRemoved] = useState(false)
  const removeButtons = useRef(new Map())
  const cancelButton = useRef(null)
  const section = useRef(null)

  useEffect(() => {
    if (confirming !== null) cancelButton.current?.focus()
  }, [confirming])

  function cancelRemoval() {
    const id = confirming
    setConfirming(null)
    requestAnimationFrame(() => removeButtons.current.get(id)?.focus())
  }

  async function confirmRemoval() {
    const id = confirming
    if (busy) return
    setBusy(true)
    setProblem(null)
    setRemoveProblem(null)
    setRemoved(false)
    try {
      await removeComplaintPhoto(complaintId, id)
      setRemoved(true)
    } catch (error) {
      if (error?.status !== 404) setRemoveProblem(removeFailure(error))
    }
    setConfirming(null)
    setBusy(false)
    reload()
    requestAnimationFrame(() => section.current?.focus())
  }

  async function choose(event) {
    const [file] = event.target.files
    event.target.value = ''
    if (!file || busy) return
    const reason = checkPhoto(file)
    if (reason) {
      setProblem(reason)
      return
    }
    setProblem(null)
    setBusy(true)
    try {
      await uploadComplaintPhoto(complaintId, file)
      reload()
    } catch (error) {
      setProblem(photoFailure(error))
    }
    setBusy(false)
  }

  if (status === 'ready' && photos.length === 0 && !canAdd) return null

  return (
    <div className={styles.fact}>
      <dt>{t('photos.title')}</dt>
      <dd className={styles.photos} ref={section} tabIndex={-1}>
        {status === 'loading' && <p role="status">{t('photos.loading')}</p>}
        {status === 'error' && (
          <p role="alert" className={styles.photoProblem}>
            <Icon name="error" size={18} />
            <span>{t('photos.loadError')}</span>
          </p>
        )}
        {photos.length > 0 && (
          <ul className={styles.photoList}>
            {photos.map((photo, index) => (
              <li key={photo.id}>
                <a href={photo.url} target="_blank" rel="noopener noreferrer" className={styles.photoLink}>
                  <img
                    className={styles.photo}
                    src={photo.url}
                    alt={t('photos.alt', { number: formatNumber(index + 1, language) })}
                  />
                </a>
                {canAdd &&
                  (confirming === photo.id ? (
                    <div className={styles.confirm} role="group" aria-label={t('photos.removeConfirm')}>
                      <p>{t('photos.removeConfirm')}</p>
                      <button type="button" className={styles.confirmYes} onClick={confirmRemoval} disabled={busy}>
                        {t('photos.removeYes')}
                      </button>
                      <button
                        type="button"
                        className={styles.confirmNo}
                        onClick={cancelRemoval}
                        disabled={busy}
                        ref={cancelButton}
                      >
                        {t('photos.removeCancel')}
                      </button>
                    </div>
                  ) : (
                    <button
                      type="button"
                      className={styles.removePhoto}
                      onClick={() => setConfirming(photo.id)}
                      disabled={busy}
                      ref={(node) => {
                        if (node) removeButtons.current.set(photo.id, node)
                        else removeButtons.current.delete(photo.id)
                      }}
                      aria-label={t('photos.removeNumber', { number: formatNumber(index + 1, language) })}
                    >
                      {t('photos.removeButton')}
                    </button>
                  ))}
              </li>
            ))}
          </ul>
        )}
        {status === 'ready' && photos.length === 0 && <p>{t('photos.none')}</p>}
        <p role="status" className={styles.photoHint}>
          {removed ? t('photos.removed') : ''}
        </p>
        <div role="alert">
          {removeProblem && (
            <p className={styles.photoProblem}>
              <Icon name="error" size={18} />
              <span>{t(`photos.removeErrors.${removeProblem}`, { defaultValue: t('photos.removeErrors.unknown') })}</span>
            </p>
          )}
          {problem && (
            <p className={styles.photoProblem}>
              <Icon name="error" size={18} />
              <span>
                {t(`photos.errors.${problem}`, {
                  name: '',
                  max: formatNumber(PHOTO_LIMITS.max, language),
                  size: formatNumber(PHOTO_LIMITS.maxBytes / (1024 * 1024), language),
                  defaultValue: t('photos.errors.unknown'),
                })}
              </span>
            </p>
          )}
        </div>
        {canAdd && status === 'ready' && (
          <>
            <label className={`${styles.addPhoto} ${full || busy ? styles.addPhotoOff : ''}`}>
              <input
                type="file"
                className="sr-only"
                accept={PHOTO_LIMITS.types.join(',')}
                onChange={choose}
                disabled={full || busy}
              />
              <Icon name="add" size={20} />
              <span>{busy ? t('photos.adding') : t('photos.add')}</span>
            </label>
            <p className={styles.photoHint}>
              {t('photos.count', {
                used: formatNumber(photos.length, language),
                max: formatNumber(PHOTO_LIMITS.max, language),
              })}
            </p>
          </>
        )}
      </dd>
    </div>
  )
}
