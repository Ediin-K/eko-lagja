const BASE = '/api'

const DEV_USER_HEADERS = import.meta.env.DEV
  ? {
      'X-Stub-User-Id': import.meta.env.VITE_STUB_USER_ID ?? '1',
      'X-Stub-Role': import.meta.env.VITE_STUB_ROLE ?? 'RESIDENT',
    }
  : {}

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
    headers: { 'Content-Type': 'application/json', ...DEV_USER_HEADERS, ...options.headers },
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
