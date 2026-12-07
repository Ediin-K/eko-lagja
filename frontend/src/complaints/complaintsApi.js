import { request } from '../api/client'
import sampleCategories from './data/sampleCategories.json'

export async function getComplaintCategories(language) {
  return sampleCategories.map((category) => ({
    id: category.id,
    name: category.name[language] ?? category.name.sq,
    description: category.description[language] ?? category.description.sq,
  }))
}

export function submitComplaint(complaint) {
  return request('/complaints', { method: 'POST', body: JSON.stringify(complaint) })
}

export function listComplaints(status) {
  const query = status ? `?status=${encodeURIComponent(status)}` : ''
  return request(`/complaints${query}`)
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
