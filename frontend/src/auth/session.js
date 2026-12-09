import { useSyncExternalStore } from 'react'

const STORAGE_KEY = 'ekolagja-session'
const listeners = new Set()
let cached

function read() {
  try {
    const saved = JSON.parse(localStorage.getItem(STORAGE_KEY))
    if (saved?.token && saved?.user?.id && saved?.user?.role) return saved
  } catch {}
  return null
}

export function getSession() {
  if (cached === undefined) cached = read()
  return cached
}

function publish(next) {
  cached = next
  listeners.forEach((listener) => listener())
}

export function saveSession(session) {
  const next = { token: session.token, user: session.user }
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(next))
  } catch {}
  publish(next)
}

export function clearSession() {
  try {
    localStorage.removeItem(STORAGE_KEY)
  } catch {}
  publish(null)
}

function subscribe(listener) {
  listeners.add(listener)
  function onStorage(event) {
    if (event.key === STORAGE_KEY) {
      cached = undefined
      listener()
    }
  }
  window.addEventListener('storage', onStorage)
  return () => {
    listeners.delete(listener)
    window.removeEventListener('storage', onStorage)
  }
}

export function useSession() {
  return useSyncExternalStore(subscribe, getSession)
}
