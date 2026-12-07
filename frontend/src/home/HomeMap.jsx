import { useEffect, useRef, useState } from 'react'
import { cx } from '../common/cx'
import { createTileLayer, loadLeaflet } from '../common/map/leaflet'
import MapAttribution from '../common/map/MapAttribution'
import styles from './HomeMap.module.css'

const ZOOM = 17

export default function HomeMap({ position, markerRef }) {
  const elementRef = useRef(null)
  const [shown, setShown] = useState(false)
  const { latitude, longitude } = position

  useEffect(() => {
    const element = elementRef.current
    let active = true
    let map
    let observer
    loadLeaflet()
      .then((L) => {
        if (!active) return
        map = L.map(element, {
          zoomControl: false,
          attributionControl: false,
          dragging: false,
          touchZoom: false,
          scrollWheelZoom: false,
          doubleClickZoom: false,
          boxZoom: false,
          keyboard: false,
          zoomAnimation: false,
          fadeAnimation: false,
        })
        const centre = () => {
          map.invalidateSize({ pan: false })
          map.setView([latitude, longitude], ZOOM, { animate: false })
          const marker = markerRef.current?.getBoundingClientRect()
          if (!marker) return
          const area = element.getBoundingClientRect()
          const size = map.getSize()
          map.panBy(
            [
              size.x / 2 - (marker.left + marker.width / 2 - area.left),
              size.y / 2 - (marker.top + marker.height / 2 - area.top),
            ],
            { animate: false },
          )
        }
        centre()
        const tiles = createTileLayer(L)
        tiles.once('tileload', () => setShown(true))
        tiles.addTo(map)
        observer = new ResizeObserver(centre)
        observer.observe(element)
      })
      .catch(() => {})
    return () => {
      active = false
      observer?.disconnect()
      map?.remove()
      setShown(false)
    }
  }, [latitude, longitude, markerRef])

  return (
    <>
      <div className={cx(styles.backdrop, shown && styles.shown)} aria-hidden="true">
        <div ref={elementRef} className={styles.map} />
      </div>
      {shown && <MapAttribution className={styles.attribution} />}
    </>
  )
}
