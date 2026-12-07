const STORAGE_KEY = 'ekolagja-theme'
const BAR_COLORS = { light: '#1E7A4C', dark: '#123322' }

const listeners = new Set()
const deviceDark = window.matchMedia('(prefers-color-scheme: dark)')

function deviceTheme() {
  return deviceDark.matches ? 'dark' : 'light'
}

function show(theme) {
  document.documentElement.dataset.theme = theme
  document.querySelector('meta[name="theme-color"]')?.setAttribute('content', BAR_COLORS[theme])
  listeners.forEach((listener) => listener())
}

export function currentTheme() {
  return document.documentElement.dataset.theme === 'dark' ? 'dark' : 'light'
}

export function themePreference() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY)
    return saved === 'light' || saved === 'dark' ? saved : 'system'
  } catch {
    return 'system'
  }
}

export function subscribeTheme(listener) {
  listeners.add(listener)
  return () => listeners.delete(listener)
}

export function applyTheme(theme) {
  try {
    localStorage.setItem(STORAGE_KEY, theme)
  } catch {}
  show(theme)
}

export function followDeviceTheme() {
  try {
    localStorage.removeItem(STORAGE_KEY)
  } catch {}
  show(deviceTheme())
}

deviceDark.addEventListener('change', () => {
  if (themePreference() === 'system') show(deviceTheme())
})
