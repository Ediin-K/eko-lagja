import { readStubUser, stubHeaders } from '../dev/stubUsers'

const BASE = '/api'

export function currentUser() {
  if (!import.meta.env.DEV) return null
  const user = readStubUser()
  return user.role ? { id: user.id, role: user.role, departmentId: user.departmentId ?? null } : null
}

function userHeaders() {
  return import.meta.env.DEV ? stubHeaders(readStubUser()) : {}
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

export async function request(path, options = {}) {
  const res = await fetch(BASE + path, {
    ...options,
    headers: { 'Content-Type': 'application/json', ...userHeaders(), ...options.headers },
  })
  if (!res.ok) {
    const body = await res.json().catch(() => ({}))
    throw new ApiError(res.status, body)
  }
  return res.status === 204 ? null : res.json()
}

export const noticesApi = {
  list: () => request('/notices'),
  create: (data) => request('/notices', { method: 'POST', body: JSON.stringify(data) }),
  remove: (id) => request(`/notices/${id}`, { method: 'DELETE' }),
}

export const complaintsApi = {
  list: () => request('/complaints'),
  create: (data) => request('/complaints', { method: 'POST', body: JSON.stringify(data) }),
  updateStatus: (id, status) => request(`/complaints/${id}/status?status=${status}`, { method: 'PATCH' }),
}
