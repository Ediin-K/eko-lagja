import { formatNumber } from '../common/format'

const FILE_KINDS = { 'application/pdf': 'PDF', 'image/jpeg': 'JPG', 'image/png': 'PNG' }
const KB = 1024
const MB = KB * 1024

export function localDay(value) {
  const [year, month, day] = value.split('-').map(Number)
  return new Date(year, month - 1, day)
}

export function scopeOf(notice, { neighbourhoodId, names }) {
  const ids = notice.neighbourhoodIds
  if (ids.length === 0) return { key: 'municipality' }
  if (neighbourhoodId && ids.includes(neighbourhoodId)) {
    return { key: 'yourNeighbourhood', name: names[neighbourhoodId] }
  }
  if (ids.every((id) => names[id])) return { key: 'named', names: ids.map((id) => names[id]).join(', ') }
  return { key: 'neighbourhoods', count: ids.length }
}

export function fileKind(contentType) {
  return FILE_KINDS[contentType] ?? contentType.split('/').pop().toUpperCase()
}

export function fileSize(bytes, language, t) {
  if (bytes < MB) return t('detail.size.kb', { size: formatNumber(Math.max(1, Math.round(bytes / KB)), language) })
  return t('detail.size.mb', { size: formatNumber(Math.round((bytes / MB) * 10) / 10, language) })
}
