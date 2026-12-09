import { request } from '../api/client'

export const adminApi = {
  officials: () => request('/admin/officials'),
  departments: () => request('/admin/departments'),
  createOfficial: (data) => request('/admin/officials', { method: 'POST', body: JSON.stringify(data) }),
}
