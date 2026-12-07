const REASONS = { 1: 'DENIED', 2: 'UNAVAILABLE', 3: 'TIMEOUT' }

export function toPoint(latitude, longitude, digits = 6) {
  const wrapped = ((((longitude + 180) % 360) + 360) % 360) - 180
  return {
    latitude: Number(Math.min(90, Math.max(-90, latitude)).toFixed(digits)),
    longitude: Number(wrapped.toFixed(digits)),
  }
}

export function locate(options) {
  return new Promise((resolve, reject) => {
    if (!navigator.geolocation) {
      reject('UNSUPPORTED')
      return
    }
    navigator.geolocation.getCurrentPosition(
      (position) => resolve(toPoint(position.coords.latitude, position.coords.longitude)),
      (error) => reject(REASONS[error.code] ?? 'UNAVAILABLE'),
      { timeout: 10000, maximumAge: 60000, ...options },
    )
  })
}
