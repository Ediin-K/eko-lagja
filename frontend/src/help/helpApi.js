import { request } from '../api/client'

const PATH = '/help-posts'

function postPath(id) {
  return PATH + '/' + encodeURIComponent(id)
}

function send(path, data, signal) {
  return request(path, { method: 'POST', body: JSON.stringify(data), signal })
}

export function listHelpPosts({ type, status, page, size } = {}, signal) {
  const params = new URLSearchParams()
  if (type) params.set('type', type)
  if (status) params.set('status', status)
  if (page) params.set('page', page)
  if (size) params.set('size', size)
  const query = params.toString()
  return request(query ? PATH + '?' + query : PATH, { signal })
}

export function getHelpPost(id, signal) {
  return request(postPath(id), { signal })
}

export function publishHelpPost(post, signal) {
  return send(PATH, post, signal)
}

export function respondToHelpPost(id, message) {
  return send(postPath(id) + '/responses', { message })
}

export function acceptHelpResponse(id, responseId) {
  return send(postPath(id) + '/responses/' + encodeURIComponent(responseId) + '/accept')
}

export function declineHelpResponse(id, responseId) {
  return send(postPath(id) + '/responses/' + encodeURIComponent(responseId) + '/decline')
}

export function closeHelpPost(id) {
  return send(postPath(id) + '/close')
}
