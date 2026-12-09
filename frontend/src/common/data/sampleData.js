import en from './sample/en.json'
import sq from './sample/sq.json'

const TEXTS = { sq, en }
const MINUTE = 60 * 1000
const HOUR = 60 * MINUTE
const DAY = 24 * HOUR
const loadedAt = Date.now()

function ago(milliseconds) {
  return new Date(loadedAt - milliseconds).toISOString()
}

function later(milliseconds) {
  return new Date(loadedAt + milliseconds).toISOString()
}

function nextFridayAt(hour) {
  const date = new Date(loadedAt)
  date.setDate(date.getDate() + ((5 - date.getDay() + 7) % 7 || 7))
  date.setHours(hour, 0, 0, 0)
  return date.toISOString()
}

export function sampleTexts(language) {
  return TEXTS[language] ?? TEXTS.sq
}

export const sample = {
  resident: { id: 1, neighbourhoodId: 1 },
  notices: [
    {
      id: 41,
      urgent: true,
      publishedAt: ago(3 * HOUR),
      startsAt: nextFridayAt(9),
      endsAt: nextFridayAt(13),
    },
  ],
  polls: [
    {
      id: 8,
      closesAt: later(5 * DAY),
      options: [
        { id: 81, votes: 98 },
        { id: 82, votes: 71 },
        { id: 83, votes: 45 },
      ],
      myVote: null,
    },
  ],
  helpPosts: [{ id: 23, createdAt: ago(2 * HOUR) }],
}
