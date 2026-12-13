import { currentUser, request } from '../../api/client'
import { getSession } from '../../auth/session'
import { getComplaint, listComplaints } from '../../complaints/complaintsApi'
import { getNotice, listNoticesFor } from '../../notices/noticesApi'
import { TYPE_MODULE } from '../notifications/notificationsContext'
import { sample, sampleTexts } from './sampleData'

export const USES_SAMPLE_DATA = true

const ITEM_DETAILS = {
  COMPLAINT_STATUS_CHANGED: async (id) => {
    const { title, status } = await getComplaint(id)
    return { subject: title, currentStatus: status }
  },
  NEW_NOTICE: async (id) => {
    const { notice } = await getNotice(id)
    return { subject: notice.title }
  },
}

function pollWithTexts(poll, language) {
  const texts = sampleTexts(language).polls[poll.id]
  return {
    ...poll,
    question: texts.question,
    options: poll.options.map((option) => ({ ...option, text: texts.options[option.id] })),
  }
}

export async function getCurrentResident() {
  const user = getSession()?.user
  if (!user) return null
  const name = (user.fullName ?? '').trim()
  return { id: user.id, firstName: name.split(/\s+/)[0] || null, neighbourhood: null }
}

async function listNotifications() {
  try {
    const { items } = await request('/notifications')
    return items.filter((item) => Object.hasOwn(TYPE_MODULE, item.type))
  } catch (error) {
    if (error.status === 403) return []
    throw error
  }
}

export async function getNotifications() {
  const items = await listNotifications()
  const loaded = new Map()
  function itemDetails({ type, itemId }) {
    const key = `${type}:${itemId}`
    if (!loaded.has(key)) {
      loaded.set(key, ITEM_DETAILS[type]?.(itemId).catch(() => ({})) ?? Promise.resolve({}))
    }
    return loaded.get(key)
  }
  return Promise.all(items.map(async (item) => ({ ...item, ...(await itemDetails(item)) })))
}

export function markNotificationRead(notificationId) {
  return request(`/notifications/${encodeURIComponent(notificationId)}/read`, { method: 'POST' })
}

export async function getLatestNotice() {
  try {
    const [latest] = await listNoticesFor(getSession()?.user)
    return latest ?? null
  } catch {
    return null
  }
}

export async function getMyLatestComplaint() {
  if (currentUser()?.role === 'OFFICIAL') return null
  try {
    const {
      items: [latest],
    } = await listComplaints({ size: 1 })
    return latest ? await getComplaint(latest.id) : null
  } catch {
    return null
  }
}

export async function getOpenPoll(language) {
  const poll = sample.polls[0]
  return poll ? pollWithTexts(poll, language) : null
}

export async function voteInPoll(pollId, optionId, language) {
  const poll = sample.polls.find((item) => item.id === pollId)
  const option = poll?.options.find((item) => item.id === optionId)
  if (!option || poll.myVote != null) throw new Error('VOTE_NOT_ALLOWED')
  option.votes += 1
  poll.myVote = optionId
  return pollWithTexts(poll, language)
}

export async function getLatestHelpPost(language) {
  const post = sample.helpPosts[0]
  if (!post) return null
  return { ...post, ...sampleTexts(language).helpPosts[post.id] }
}
