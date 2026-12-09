export const LIMITS = { fullName: 150, passwordMin: 8, passwordMaxBytes: 72 }

export const FIELDS = ['fullName', 'email', 'password', 'departmentId']

const EMAIL = /^[^@\s]+@[^@\s]+\.[^@\s]+$/

export const EMPTY_OFFICIAL = { fullName: '', email: '', password: '', departmentId: '' }

export function checkOfficial(values) {
  const name = values.fullName.trim()
  const email = values.email.trim()
  const found = {}
  if (!name) found.fullName = 'MISSING'
  else if (name.length < 2) found.fullName = 'TOO_SHORT'
  else if (name.length > LIMITS.fullName) found.fullName = 'TOO_LONG'
  if (!email) found.email = 'MISSING'
  else if (!EMAIL.test(email)) found.email = 'INVALID'
  if (!values.password) found.password = 'MISSING'
  else if (values.password.length < LIMITS.passwordMin) found.password = 'TOO_SHORT'
  else if (new TextEncoder().encode(values.password).length > LIMITS.passwordMaxBytes) found.password = 'TOO_LONG'
  if (values.departmentId === '') found.departmentId = 'MISSING'
  return found
}

export function toOfficialRequest(values) {
  return {
    fullName: values.fullName.trim(),
    email: values.email.trim(),
    password: values.password,
    departmentId: Number(values.departmentId),
  }
}

export function failureOf(error) {
  if (!error?.status) return { banner: 'network' }
  if (error.code === 'INVALID_OFFICIAL' && FIELDS.includes(error.field)) {
    return { problems: { [error.field]: error.reason } }
  }
  if (error.code === 'EMAIL_TAKEN') return { problems: { email: 'TAKEN' } }
  if (error.status === 403) return { banner: 'notAllowed' }
  if (error.status === 401) return { banner: 'loggedOut' }
  return { banner: 'unknown' }
}
