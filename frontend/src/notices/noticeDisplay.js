import { formatNumber } from '../common/format'

const FILE_KINDS = { 'application/pdf': 'PDF', 'image/jpeg': 'JPG', 'image/png': 'PNG' }
const KB = 1024
const MB = KB * 1024

export function localDay(value) {
  const [year, month, day] = value.split('-').map(Number)
  return new Date(year, month - 1, day)
}

export function scopeOf(notice, resident) {
  if (notice.neighbourhoodIds.length === 0) return { key: 'municipality' }
  if (resident?.neighbourhoodId && notice.neighbourhoodIds.includes(resident.neighbourhoodId)) {
    return { key: 'yourNeighbourhood', name: resident.neighbourhood }
  }
  return { key: 'neighbourhoods', count: notice.neighbourhoodIds.length }
}

export function fileKind(contentType) {
  return FILE_KINDS[contentType] ?? contentType.split('/').pop().toUpperCase()
}

export function fileSize(bytes, language, t) {
  if (bytes < MB) return t('detail.size.kb', { size: formatNumber(Math.max(1, Math.round(bytes / KB)), language) })
  return t('detail.size.mb', { size: formatNumber(Math.round((bytes / MB) * 10) / 10, language) })
}
