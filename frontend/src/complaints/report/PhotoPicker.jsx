import { useId } from 'react'
import { useTranslation } from 'react-i18next'
import { cx } from '../../common/cx'
import { formatNumber } from '../../common/format'
import Icon from '../../common/icons/Icon'
import { PHOTO_LIMITS } from './photoRules'
import styles from './PhotoPicker.module.css'

export default function PhotoPicker({ selection, disabled }) {
  const { t, i18n } = useTranslation('complaints')
  const language = i18n.resolvedLanguage
  const id = useId()
  const hintId = `${id}-hint`
  const { photos, rejected, add, remove } = selection
  const full = photos.length >= PHOTO_LIMITS.max

  function choose(event) {
    add([...event.target.files])
    event.target.value = ''
  }

  return (
    <fieldset className={styles.field} aria-describedby={hintId}>
      <legend className={styles.label}>{t('photos.label')}</legend>
      <p id={hintId} className={styles.hint}>
        {t('photos.hint', {
          max: formatNumber(PHOTO_LIMITS.max, language),
          size: formatNumber(PHOTO_LIMITS.maxBytes / (1024 * 1024), language),
        })}
      </p>
      <div role="alert">
        {rejected.map((problem) => (
          <p key={`${problem.name}-${problem.reason}`} className={styles.problem}>
            <Icon name="error" size={18} />
            <span>
              {t(`photos.errors.${problem.reason}`, {
                name: problem.name,
                max: formatNumber(PHOTO_LIMITS.max, language),
                size: formatNumber(PHOTO_LIMITS.maxBytes / (1024 * 1024), language),
                defaultValue: t('photos.errors.unknown'),
              })}
            </span>
          </p>
        ))}
      </div>
      {photos.length > 0 && (
        <ul className={styles.list}>
          {photos.map((photo, index) => (
            <li key={photo.key} className={styles.item}>
              <img
                className={styles.thumb}
                src={photo.url}
                alt={t('photos.previewAlt', { number: formatNumber(index + 1, language) })}
              />
              <span className={styles.name}>{photo.file.name}</span>
              <button
                type="button"
                className={styles.remove}
                onClick={() => remove(photo.key)}
                disabled={disabled}
                aria-label={t('photos.remove', { name: photo.file.name })}
              >
                <Icon name="close" size={20} />
              </button>
            </li>
          ))}
        </ul>
      )}
      <label className={cx(styles.add, (full || disabled) && styles.addOff)}>
        <input
          type="file"
          className="sr-only"
          accept={PHOTO_LIMITS.types.join(',')}
          multiple
          onChange={choose}
          disabled={full || disabled}
        />
        <Icon name="add" size={20} />
        <span>{t(photos.length > 0 ? 'photos.addMore' : 'photos.add')}</span>
      </label>
      <p className={styles.count}>
        {t('photos.count', {
          used: formatNumber(photos.length, language),
          max: formatNumber(PHOTO_LIMITS.max, language),
        })}
      </p>
    </fieldset>
  )
}
