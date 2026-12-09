import { clearSession, getSession } from '../auth/session'

const BASE = '/api'

export function currentUser() {
  const user = getSession()?.user
  return user ? { id: user.id, role: user.role, departmentId: user.departmentId ?? null } : null
}

function userHeaders() {
  const token = getSession()?.token
  return token ? { Authorization: `Bearer ${token}` } : {}
}

export class ApiError extends Error {
  constructor(status, body) {
    super(body.error || `Request failed (${status})`)
    this.status = status
    this.code = body.error
    this.field = body.field
    this.reason = body.reason
  }
}

async function send(path, options) {
  const upload = options.body instanceof FormData
  const res = await fetch(BASE + path, {
    ...options,
    headers: { ...(upload ? {} : { 'Content-Type': 'application/json' }), ...userHeaders(), ...options.headers },
  })
  if (res.status === 401 && getSession() && !path.startsWith('/auth/')) clearSession()
  if (!res.ok) {
    const body = await res.json().catch(() => ({}))
    throw new ApiError(res.status, body)
  }
  return res
}

export async function request(path, options = {}) {
  const res = await send(path, options)
  return res.status === 204 ? null : res.json()
}

export async function requestBlob(path, options = {}) {
  const res = await send(path, options)
  return res.blob()
}

export const noticesApi = {
  list: () => request('/notices'),
  create: (data) => request('/notices', { method: 'POST', body: JSON.stringify(data) }),
  remove: (id) => request(`/notices/${id}`, { method: 'DELETE' }),
}
