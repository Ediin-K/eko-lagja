import { currentUser, request } from '../../api/client'
import { getSession } from '../../auth/session'
import { getComplaint, listComplaints } from '../../complaints/complaintsApi'
import { getHelpPost, listHelpPosts } from '../../help/helpApi'
import { getNotice, listNoticesFor } from '../../notices/noticesApi'
import { TYPE_MODULE } from '../notifications/notificationsContext'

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

export async function getCurrentResident() {
  const user = getSession()?.user
  if (!user) return null
  const name = (user.fullName ?? '').trim()
  return { id: user.id, firstName: name.split(/\s+/)[0] || null, neighbourhoodId: user.neighbourhoodId ?? null, neighbourhood: null }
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

export async function getOpenPoll() {
  try {
    const now = Date.now()
    const polls = await request('/polls')
    const poll = polls.find((item) => new Date(item.startDate).getTime() <= now && new Date(item.endDate).getTime() > now)
    return poll ? {
      ...poll,
      closesAt: poll.endDate,
      options: poll.options.map((option) => ({ ...option, votes: option.voteCount })),
    } : null
  } catch {
    return null
  }
}

export async function getLatestHelpPost() {
  try {
    const [latest] = await listHelpPosts({ status: 'OPEN', size: 1 })
    if (!latest) return null
    const post = await getHelpPost(latest.id)
    return {
      id: post.id,
      title: post.title,
      description: post.description,
      createdAt: post.publishedAt,
      place: post.category,
      authorInitial: post.title.trim().charAt(0).toUpperCase(),
    }
  } catch {
    return null
  }
}
