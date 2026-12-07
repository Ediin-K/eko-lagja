import { useId, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { cx } from '../../common/cx'
import Icon from '../../common/icons/Icon'
import { locate } from '../../common/map/location'
import MapView from '../../common/map/MapView'
import styles from './ReportProblem.module.css'

const PILOT_VIEW = { latitude: 42.6629, longitude: 21.1655, zoom: 13 }
const CLOSE_ZOOM = 17

export default function LocationPicker({ value, onChange }) {
  const { t } = useTranslation('complaints')
  const id = useId()
  const titleId = `${id}-title`
  const hintId = `${id}-hint`
  const howToId = `${id}-how-to`
  const [open, setOpen] = useState(false)
  const [view, setView] = useState(PILOT_VIEW)
  const [locating, setLocating] = useState(false)
  const [problem, setProblem] = useState(null)
  const [removed, setRemoved] = useState(false)
  const mapRef = useRef(null)
  const requestRef = useRef(0)

  function stopLocating() {
    requestRef.current += 1
    setLocating(false)
  }

  function place(point) {
    stopLocating()
    setProblem(null)
    setRemoved(false)
    onChange(point)
  }

  function remove() {
    stopLocating()
    setRemoved(true)
    onChange(null)
    mapRef.current?.focus()
  }

  function placeAtCentre() {
    const centre = mapRef.current?.center()
    if (centre) place(centre)
  }

  async function useMyLocation() {
    if (locating) return
    const request = ++requestRef.current
    setLocating(true)
    setProblem(null)
    try {
      const point = await locate({ enableHighAccuracy: true })
      if (request !== requestRef.current) return
      setView({ ...point, zoom: CLOSE_ZOOM, key: request })
      setOpen(true)
      setLocating(false)
      setRemoved(false)
      onChange(point)
    } catch (reason) {
      if (request !== requestRef.current) return
      setLocating(false)
      setProblem(reason)
    }
  }

  let message = ''
  if (locating) message = t('report.location.locating')
  else if (value) {
    message = t('report.location.placed', {
      latitude: value.latitude.toFixed(5),
      longitude: value.longitude.toFixed(5),
    })
  } else if (removed) message = t('report.location.removed')
  else if (open) message = t('report.location.noPin')

  return (
    <div className={styles.field} role="group" aria-labelledby={titleId} aria-describedby={hintId}>
      <p id={titleId} className={cx(styles.label, styles.locationLabel)}>
        {t('report.location.label')}
      </p>
      <p id={hintId} className={styles.hint}>
        {t('report.location.hint')}
      </p>
      <div className={styles.locationActions}>
        <button
          type="button"
          className={cx(styles.button, styles.outline, styles.iconButton)}
          onClick={useMyLocation}
          aria-disabled={locating || undefined}
        >
          <Icon name="location_on" filled size={20} />
          <span>{t('report.location.useMine')}</span>
        </button>
        {!open && (
          <button type="button" className={cx(styles.button, styles.outline)} onClick={() => setOpen(true)}>
            {t('report.location.choose')}
          </button>
        )}
      </div>
      <div role="alert">
        {problem && (
          <p className={cx(styles.formProblem, styles.locationProblem)}>
            <Icon name="error" />
            <span>{t(`report.location.errors.${problem}`)}</span>
          </p>
        )}
      </div>
      {open && (
        <>
          <p id={howToId} className={styles.hint}>
            {t('report.location.howTo')}
          </p>
          <MapView
            ref={mapRef}
            view={view}
            pin={value}
            onPick={place}
            label={t('report.location.mapLabel')}
            role="application"
            describedBy={howToId}
            crosshair
            autoFocus
          />
          <div className={styles.locationActions}>
            <button type="button" className={cx(styles.button, styles.outline)} onClick={placeAtCentre}>
              {t('report.location.placeCentre')}
            </button>
            {value && (
              <button type="button" className={cx(styles.button, styles.quiet, styles.iconButton)} onClick={remove}>
                <Icon name="close" size={20} />
                <span>{t('report.location.remove')}</span>
              </button>
            )}
          </div>
        </>
      )}
      <p role="status" className={styles.locationStatus}>
        {message}
      </p>
    </div>
  )
}
