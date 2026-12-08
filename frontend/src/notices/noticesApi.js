import { request } from '../api/client'

export function listNotices(neighbourhoodId) {
  const query = neighbourhoodId ? `?neighbourhoodId=${encodeURIComponent(neighbourhoodId)}` : ''
  return request(`/notices${query}`)
}

export function getNotice(id) {
  return request(`/notices/${encodeURIComponent(id)}`)
}

export function noticeFileUrl(fileId) {
  return `/api/notices/files/${encodeURIComponent(fileId)}`
}
