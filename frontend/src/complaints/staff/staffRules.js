export const LIMITS = { note: 1000, response: 4000, internalNote: 1000 }

export const NEXT_STATUSES = {
  RECEIVED: ['IN_PROGRESS', 'REJECTED'],
  IN_PROGRESS: ['RESOLVED', 'REJECTED'],
  RESOLVED: ['IN_PROGRESS'],
  REJECTED: ['IN_PROGRESS'],
}

export const CLOSED = ['RESOLVED', 'REJECTED']

export function checkText(value, max, { required = true } = {}) {
  const text = value.trim()
  if (required && text === '') return 'MISSING'
  if (text.length > max) return 'TOO_LONG'
  return undefined
}

export function officialName(official, t) {
  return official.name ?? t('staff.officialNumber', { id: official.id })
}

export function failureOf(error) {
  if (!error?.status) return { formKey: 'network' }
  if (error.code === 'INVALID_COMPLAINT' && error.field) return { field: error.field, reason: error.reason }
  if (error.code === 'NOTE_REQUIRED') return { field: 'note', reason: 'REQUIRED' }
  if (error.code === 'CONFLICT') return { formKey: 'conflict', refresh: true }
  if (error.code === 'STATUS_CHANGE_NOT_ALLOWED') return { formKey: 'statusNotAllowed', refresh: true }
  if (error.code === 'RESPONSE_NOT_ALLOWED') return { formKey: `response${error.reason}`, refresh: true }
  if (error.status === 403 || error.status === 404) return { formKey: 'noAccess' }
  return { formKey: 'unknown' }
}

export function describedBy(...ids) {
  return ids.filter(Boolean).join(' ') || undefined
}

export function focusControl(formElement, name) {
  const control = formElement?.elements.namedItem(name)
  if (control instanceof RadioNodeList) {
    ;([...control].find((input) => input.checked) ?? control[0])?.focus()
  } else {
    control?.focus()
  }
}
