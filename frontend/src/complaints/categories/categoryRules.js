import { checkText } from '../staff/staffRules'

export const LIMITS = { name: 100, description: 500 }

export const FIELDS = ['name', 'description', 'departmentId']

export function checkCategory(values) {
  const found = {
    name: checkText(values.name, LIMITS.name),
    description: checkText(values.description, LIMITS.description),
    departmentId: values.departmentId === '' ? 'MISSING' : undefined,
  }
  return Object.fromEntries(Object.entries(found).filter(([, reason]) => reason))
}

export function toCategoryRequest(values) {
  return {
    name: values.name.trim(),
    description: values.description.trim(),
    departmentId: Number(values.departmentId),
  }
}

export function failureOf(error) {
  if (!error?.status) return { formKey: 'network' }
  if (error.code === 'INVALID_COMPLAINT' && FIELDS.includes(error.field)) {
    return { problems: { [error.field]: error.reason } }
  }
  if (error.code === 'CATEGORY_HAS_OPEN_COMPLAINTS') return { problems: { departmentId: 'OPEN_COMPLAINTS' } }
  if (error.status === 403) return { formKey: 'noAccess' }
  if (error.status === 404) return { formKey: 'gone' }
  return { formKey: 'unknown' }
}
