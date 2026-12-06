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
