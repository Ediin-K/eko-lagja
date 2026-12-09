export const PHOTO_LIMITS = { max: 5, maxBytes: 10 * 1024 * 1024, types: ['image/jpeg', 'image/png'] }

export function checkPhoto(file) {
  if (!PHOTO_LIMITS.types.includes(file.type)) return 'TYPE_NOT_ALLOWED'
  if (file.size === 0) return 'EMPTY'
  if (file.size > PHOTO_LIMITS.maxBytes) return 'TOO_LARGE'
  return undefined
}

export function photoFailure(error) {
  if (error?.code === 'PHOTO_REJECTED') return error.reason
  if (error?.code === 'PHOTO_NOT_ALLOWED') return error.reason
  if (error?.code === 'NOT_ALLOWED' || error?.status === 403 || error?.status === 404) return 'NOT_ALLOWED'
  if (error?.status) return 'unknown'
  return 'network'
}
