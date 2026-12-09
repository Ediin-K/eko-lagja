import { request, requestBlob } from '../api/client'

export function getComplaintCategories() {
  return request('/complaint-categories')
}

export function getDepartments() {
  return request('/complaint-categories/departments')
}

export function createCategory(category) {
  return request('/complaint-categories', { method: 'POST', body: JSON.stringify(category) })
}

export function updateCategory(id, category) {
  return request(`/complaint-categories/${encodeURIComponent(id)}`, { method: 'PUT', body: JSON.stringify(category) })
}

export function submitComplaint(complaint) {
  return request('/complaints', { method: 'POST', body: JSON.stringify(complaint) })
}

export function listComplaints({ status, page, size } = {}) {
  const params = new URLSearchParams()
  if (status) params.set('status', status)
  if (page) params.set('page', page)
  if (size) params.set('size', size)
  const query = params.toString()
  return request(query ? `/complaints?${query}` : '/complaints')
}

export function getComplaint(id) {
  return request(`/complaints/${encodeURIComponent(id)}`)
}

function complaintPath(id, action) {
  return `/complaints/${encodeURIComponent(id)}/${action}`
}

export function changeStatus(id, status, note) {
  return request(complaintPath(id, 'status'), { method: 'PATCH', body: JSON.stringify({ status, note }) })
}

export function assignOfficial(id, officialId) {
  return request(complaintPath(id, 'official'), { method: 'PUT', body: JSON.stringify({ officialId }) })
}

export function respondToComplaint(id, text) {
  return request(complaintPath(id, 'response'), { method: 'POST', body: JSON.stringify({ text }) })
}

export function addInternalNote(id, text) {
  return request(complaintPath(id, 'notes'), { method: 'POST', body: JSON.stringify({ text }) })
}

export function uploadComplaintPhoto(id, file) {
  const body = new FormData()
  body.append('file', file)
  return request(complaintPath(id, 'photos'), { method: 'POST', body })
}

export function listComplaintPhotos(id) {
  return request(complaintPath(id, 'photos'))
}

export function removeComplaintPhoto(id, photoId) {
  return request(`${complaintPath(id, 'photos')}/${encodeURIComponent(photoId)}`, { method: 'DELETE' })
}

export function fetchComplaintPhoto(id, photoId) {
  return requestBlob(`${complaintPath(id, 'photos')}/${encodeURIComponent(photoId)}`)
}
