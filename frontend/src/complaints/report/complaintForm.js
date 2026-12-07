export const LIMITS = { title: 200, description: 4000, address: 255 }

export const FIELDS = ['categoryId', 'title', 'description', 'address']

export const EMPTY_COMPLAINT = { categoryId: null, title: '', description: '', address: '', location: null }

export function checkField(field, value) {
  if (field === 'categoryId') return value == null ? 'MISSING' : undefined
  const text = value.trim()
  if (text === '') return 'MISSING'
  if (text.length > LIMITS[field]) return 'TOO_LONG'
  return undefined
}

export function checkComplaint(values) {
  const problems = {}
  for (const field of FIELDS) {
    const reason = checkField(field, values[field])
    if (reason) problems[field] = reason
  }
  return problems
}

export function firstProblemField(problems) {
  return FIELDS.find((field) => problems[field])
}

export function toSubmitRequest(values, neighbourhoodId) {
  return {
    title: values.title.trim(),
    description: values.description.trim(),
    address: values.address.trim(),
    latitude: values.location?.latitude ?? null,
    longitude: values.location?.longitude ?? null,
    categoryId: values.categoryId,
    neighbourhoodId,
  }
}

export function failureOf(error) {
  if (error?.code === 'INVALID_COMPLAINT' && FIELDS.includes(error.field)) {
    return { problems: { [error.field]: error.reason } }
  }
  if (error?.code === 'INVALID_COMPLAINT') return { formKey: `errors.${error.field}.${error.reason}` }
  if (error?.code === 'NOT_ALLOWED') return { formKey: 'errors.NOT_ALLOWED' }
  if (error?.status) return { formKey: 'errors.unknown' }
  return { formKey: 'errors.network' }
}
