const TILE_URL = import.meta.env.VITE_TILE_URL || 'https://tile.openstreetmap.org/{z}/{x}/{y}.png'

export function loadLeaflet() {
  return import('./leafletBundle').then((bundle) => bundle.default)
}

export function createTileLayer(L) {
  return L.tileLayer(TILE_URL, { maxZoom: 19, keepBuffer: 0 })
}
