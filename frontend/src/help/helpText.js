import { formatDate } from '../common/format'
import sq from './locales/sq.json'
import en from './locales/en.json'

const texts = { sq, en }

export function helpLanguage(params) {
  return params.get('lang') === 'en' ? 'en' : 'sq'
}

export function getHelpText(language, key, values = {}) {
  const template = key.split('.').reduce((branch, part) => branch?.[part], texts[language] ?? sq)
  const quantity = values.count === 0 ? 'zero' : values.count === 1 ? 'one' : 'other'
  const message = typeof template === 'string' ? template : template?.[quantity]
  return message?.replace(/\{\{(\w+)\}\}/g, (_, field) => values[field] ?? '') ?? ''
}

export function formatHelpDate(value, language, options) {
  return formatDate(value, language, { ...options, months: texts[language]?.months })
}
