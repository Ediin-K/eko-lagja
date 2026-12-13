export const LIMITS = { title: 300, content: 8000, category: 50 }

export const FIELDS = ['title', 'content', 'category', 'neighbourhoodIds', 'expiresOn', 'urgent']

export const EMPTY_NOTICE = {
  title: '',
  content: '',
  category: '',
  scope: 'municipality',
  neighbourhoodIds: [],
  urgent: false,
  expiresOn: '',
}

export function todayIso(now = new Date()) {
  const pad = (number) => String(number).padStart(2, '0')
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`
}

export function valuesOf(notice) {
  return {
    title: notice.title,
    content: notice.content,
    category: notice.category ?? '',
    scope: notice.neighbourhoodIds.length > 0 ? 'neighbourhoods' : 'municipality',
    neighbourhoodIds: notice.neighbourhoodIds,
    urgent: notice.urgent,
    expiresOn: notice.expiresOn,
  }
}

function checkText(value, max, required) {
  const length = value.trim().length
  if (length === 0) return required ? 'MISSING' : undefined
  return length > max ? 'TOO_LONG' : undefined
}

export function checkNotice(values, today = todayIso()) {
  const found = {
    title: checkText(values.title, LIMITS.title, true),
    content: checkText(values.content, LIMITS.content, true),
    category: checkText(values.category, LIMITS.category, false),
  }
  if (values.scope === 'neighbourhoods' && values.neighbourhoodIds.length === 0) found.neighbourhoodIds = 'MISSING'
  if (!values.expiresOn) found.expiresOn = 'MISSING'
  else if (values.expiresOn < today) found.expiresOn = 'PAST'
  return Object.fromEntries(Object.entries(found).filter(([, problem]) => problem))
}

export function toNoticeRequest(values) {
  return {
    title: values.title.trim(),
    content: values.content.trim(),
    category: values.category.trim() || null,
    neighbourhoodIds: values.scope === 'neighbourhoods' ? values.neighbourhoodIds : [],
    urgent: values.urgent,
    expiresOn: values.expiresOn,
  }
}

export function failureOf(error) {
  if (!error?.status) return { banner: 'network' }
  if (error.code === 'INVALID_NOTICE' && FIELDS.includes(error.field)) return { problems: { [error.field]: 'INVALID' } }
  if (error.code === 'NOTICE_NOT_ACTIVE' || error.status === 404) return { banner: 'notActive' }
  if (error.status === 401) return { banner: 'loggedOut' }
  if (error.status === 403) return { banner: 'notAllowed' }
  return { banner: 'unknown' }
}
