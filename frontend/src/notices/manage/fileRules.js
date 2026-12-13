export const FILE_LIMITS = {
  maxBytes: 10 * 1024 * 1024,
  maxMegabytes: 10,
  maxNameLength: 255,
  types: ['application/pdf', 'image/jpeg', 'image/png'],
}

export const RETRYABLE = ['NETWORK', 'UNKNOWN']

export function checkFile(file) {
  if (!FILE_LIMITS.types.includes(file.type)) return 'TYPE_NOT_ALLOWED'
  if (file.size === 0) return 'EMPTY'
  if (file.size > FILE_LIMITS.maxBytes) return 'TOO_LARGE'
  if (file.name.length > FILE_LIMITS.maxNameLength) return 'NAME_TOO_LONG'
  return undefined
}

export function fileFailure(error) {
  if (!error?.status) return 'NETWORK'
  if (error.code === 'FILE_NOT_ALLOWED') return error.reason
  if (error.code === 'NOTICE_NOT_ACTIVE' || error.status === 404) return 'NOT_ACTIVE'
  if (error.status === 413) return 'TOO_LARGE'
  if (error.status === 401 || error.status === 403) return 'NOT_ALLOWED'
  return 'UNKNOWN'
}
