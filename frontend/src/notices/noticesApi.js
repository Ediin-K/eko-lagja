import { request } from '../api/client'

export function listNotices(neighbourhoodId) {
  const query = neighbourhoodId ? `?neighbourhoodId=${encodeURIComponent(neighbourhoodId)}` : ''
  return request(`/notices${query}`)
}

export function listAllNotices() {
  return request('/notices/all')
}

export function listNoticesFor(user) {
  return user?.role === 'OFFICIAL' ? listAllNotices() : listNotices(user?.neighbourhoodId)
}

export function getNotice(id) {
  return request(`/notices/${encodeURIComponent(id)}`)
}

export function publishNotice(notice) {
  return request('/notices', { method: 'POST', body: JSON.stringify(notice) })
}

export function editNotice(id, notice) {
  return request(`/notices/${encodeURIComponent(id)}`, { method: 'PUT', body: JSON.stringify(notice) })
}

export function withdrawNotice(id) {
  return request(`/notices/${encodeURIComponent(id)}/withdraw`, { method: 'POST' })
}

export function uploadNoticeFile(id, file) {
  const body = new FormData()
  body.append('file', file)
  return request(`/notices/${encodeURIComponent(id)}/files`, { method: 'POST', body })
}

export function noticeFileUrl(fileId) {
  return `/api/notices/files/${encodeURIComponent(fileId)}`
}

export function listNeighbourhoods() {
  return request('/neighbourhoods')
}
