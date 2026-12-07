import { locate, toPoint } from './location'

const STORAGE_KEY = 'ekolagja-home-map'

let found = null

function save(choice) {
  try {
    localStorage.setItem(STORAGE_KEY, choice)
  } catch {}
}

export function homeMapChoice() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY)
    return saved === 'on' || saved === 'off' ? saved : null
  } catch {
    return 'off'
  }
}

export function lastHomePosition() {
  return homeMapChoice() === 'on' ? found : null
}

export function findHomePosition() {
  return locate({ maximumAge: 600000 }).then((point) => {
    found = toPoint(point.latitude, point.longitude, 3)
    return found
  })
}

export function turnHomeMapOn() {
  save('on')
  return findHomePosition().catch((reason) => {
    save('off')
    throw reason
  })
}

export function turnHomeMapOff() {
  found = null
  save('off')
}

export function watchLocationPermission(onState) {
  let active = true
  let permission = null
  const report = () => onState(permission.state)
  const query = navigator.permissions?.query({ name: 'geolocation' }) ?? Promise.reject()
  query
    .then((result) => {
      if (!active) return
      permission = result
      permission.addEventListener?.('change', report)
      report()
    })
    .catch(() => {
      if (active) onState('unknown')
    })
  return () => {
    active = false
    permission?.removeEventListener?.('change', report)
  }
}
