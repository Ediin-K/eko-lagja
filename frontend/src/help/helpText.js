import { useTranslation } from 'react-i18next'
import sq from './locales/sq.json'
import en from './locales/en.json'

const texts = { sq, en }
const LOCALES = { sq: 'sq-XK', en: 'en-GB' }

export function useHelpLanguage() {
  const { i18n } = useTranslation()
  return i18n.language === 'en' ? 'en' : 'sq'
}

export function getHelpText(language, key, values = {}) {
  const template = key.split('.').reduce((branch, part) => branch?.[part], texts[language] ?? sq)
  const quantity = values.count === 0 ? 'zero' : values.count === 1 ? 'one' : 'other'
  const message = typeof template === 'string' ? template : template?.[quantity]
  return message?.replace(/\{\{(\w+)\}\}/g, (_, field) => values[field] ?? '') ?? ''
}

export function formatHelpDate(value, language, { withTime = false } = {}) {
  const date = new Date(value)
  const options = { day: 'numeric', month: 'long', year: 'numeric' }
  if (withTime) {
    options.hour = '2-digit'
    options.minute = '2-digit'
  }
  const formatter = new Intl.DateTimeFormat(LOCALES[language] ?? language, options)
  const months = texts[language]?.months
  if (!months) return formatter.format(date)

  return formatter.formatToParts(date).map((part) => (
    part.type === 'month' ? months[date.getMonth()] : part.value
  )).join('')
}
