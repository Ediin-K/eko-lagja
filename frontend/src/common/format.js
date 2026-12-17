const LOCALES = { sq: 'sq-XK', en: 'en-GB' }

export function formatDate(value, language, { withTime = false, months } = {}) {
  const date = new Date(value)
  const options = { day: 'numeric', month: 'long', year: 'numeric' }
  if (withTime) {
    options.hour = '2-digit'
    options.minute = '2-digit'
  }
  const formatter = new Intl.DateTimeFormat(LOCALES[language] ?? language, options)
  if (!months) return formatter.format(date)

  return formatter.formatToParts(date).map((part) => (
    part.type === 'month' ? months[date.getMonth()] : part.value
  )).join('')
}
