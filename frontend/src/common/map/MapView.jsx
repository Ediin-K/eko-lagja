import { useEffect, useImperativeHandle, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { cx } from '../cx'
import { ICONS } from '../icons/icons'
import { createTileLayer, loadLeaflet } from './leaflet'
import { toPoint } from './location'
import MapAttribution from './MapAttribution'
import styles from './MapView.module.css'

const PIN_SVG = `<svg viewBox="0 -960 960 960" aria-hidden="true" focusable="false"><path d="${ICONS.location_on_fill1}"/></svg>`

export default function MapView({
  ref,
  view,
  pin,
  onPick,
  label,
  role = 'region',
  describedBy,
  touchDragging = true,
  crosshair = false,
  autoFocus = false,
}) {
  const { t, i18n } = useTranslation('common')
  const language = i18n.resolvedLanguage
  const elementRef = useRef(null)
  const leafletRef = useRef(null)
  const onPickRef = useRef(onPick)
  const firstRef = useRef({ view, touchDragging, autoFocus })
  const [status, setStatus] = useState('loading')
  const [tilesFailed, setTilesFailed] = useState(false)
  const draggable = Boolean(onPick)

  useEffect(() => {
    onPickRef.current = onPick
  }, [onPick])

  useImperativeHandle(
    ref,
    () => ({
      center() {
        const center = leafletRef.current?.map.getCenter()
        return center ? toPoint(center.lat, center.lng) : null
      },
      focus() {
        elementRef.current?.focus()
      },
    }),
    [],
  )

  useEffect(() => {
    const element = elementRef.current
    const first = firstRef.current
    let active = true
    let map
    let observer
    loadLeaflet()
      .then((L) => {
        if (!active) return
        map = L.map(element, {
          zoomControl: false,
          attributionControl: false,
          scrollWheelZoom: false,
          doubleClickZoom: false,
          dragging: first.touchDragging || !L.Browser.mobile,
        }).setView([first.view.latitude, first.view.longitude], first.view.zoom)
        const tiles = createTileLayer(L)
        tiles.on('tileerror', () => setTilesFailed(true))
        tiles.on('tileload', () => setTilesFailed(false))
        tiles.addTo(map)
        map.on('click', (event) => onPickRef.current?.(toPoint(event.latlng.lat, event.latlng.lng)))
        observer = new ResizeObserver(() => map.invalidateSize())
        observer.observe(element)
        leafletRef.current = { L, map }
        setStatus('ready')
        if (first.autoFocus) element.focus({ preventScroll: true })
      })
      .catch(() => {
        if (active) setStatus('failed')
      })
    return () => {
      active = false
      observer?.disconnect()
      map?.remove()
      leafletRef.current = null
    }
  }, [])

  const { latitude: viewLatitude, longitude: viewLongitude, zoom: viewZoom, key: viewKey } = view

  useEffect(() => {
    if (status !== 'ready') return
    leafletRef.current?.map.setView([viewLatitude, viewLongitude], viewZoom, { animate: false })
  }, [status, viewLatitude, viewLongitude, viewZoom, viewKey])

  useEffect(() => {
    if (status !== 'ready' || !leafletRef.current) return undefined
    const { L, map } = leafletRef.current
    const control = L.control.zoom({ zoomInTitle: t('map.zoomIn'), zoomOutTitle: t('map.zoomOut') }).addTo(map)
    return () => {
      if (leafletRef.current) control.remove()
    }
  }, [status, language, t])

  const pinLatitude = pin?.latitude
  const pinLongitude = pin?.longitude

  useEffect(() => {
    if (status !== 'ready' || !leafletRef.current || pinLatitude == null || pinLongitude == null) return undefined
    const { L, map } = leafletRef.current
    const marker = L.marker([pinLatitude, pinLongitude], {
      icon: L.divIcon({ className: styles.pin, html: PIN_SVG, iconSize: [44, 44], iconAnchor: [22, 40] }),
      draggable,
      interactive: draggable,
      keyboard: false,
    }).addTo(map)
    marker.on('dragend', () => {
      const moved = marker.getLatLng()
      onPickRef.current?.(toPoint(moved.lat, moved.lng))
    })
    if (!map.getBounds().contains(marker.getLatLng())) map.panTo(marker.getLatLng(), { animate: false })
    return () => {
      if (leafletRef.current) marker.remove()
    }
  }, [status, pinLatitude, pinLongitude, draggable])

  return (
    <div className={styles.wrapper}>
      <div className={styles.frame}>
        <div ref={elementRef} className={styles.map} role={role} aria-label={label} aria-describedby={describedBy} />
        {crosshair && status === 'ready' && <span className={styles.crosshair} aria-hidden="true" />}
        {status === 'loading' && (
          <p role="status" className={styles.overlay}>
            {t('map.loading')}
          </p>
        )}
        {status === 'failed' && (
          <p role="alert" className={styles.overlay}>
            {t('map.failed')}
          </p>
        )}
        <MapAttribution className={cx(styles.corner)} />
      </div>
      {tilesFailed && (
        <p role="status" className={styles.warning}>
          {t('map.tilesFailed')}
        </p>
      )}
    </div>
  )
}
