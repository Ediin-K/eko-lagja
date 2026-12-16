import { request } from '../api/client'

export function listPolls() {
  return request('/polls')
}

export function loadPollResults(id) {
  return request(`/polls/${encodeURIComponent(id)}/results`)
}

export function voteInPoll(id, optionIndex) {
  return request(`/polls/${encodeURIComponent(id)}/vote`, {
    method: 'POST',
    body: JSON.stringify({ optionIndex }),
  })
}

export function createPoll(poll) {
  return request('/polls', { method: 'POST', body: JSON.stringify(poll) })
}
