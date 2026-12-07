import { useCallback, useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { getCurrentResident } from '../common/data/summaries'
import { getNotice, listNotices } from './noticesApi'

function problemOf(error) {
  return error?.status === 404 || error?.status === 400 ? 'notFound' : 'failed'
}

function useLoaded(load) {
  const [state, setState] = useState({ status: 'loading' })
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    let active = true
    load()
      .then((data) => {
        if (active) setState({ status: 'ready', ...data })
      })
      .catch((error) => {
        if (active) setState({ status: 'error', problem: problemOf(error) })
      })
    return () => {
      active = false
    }
  }, [load, attempt])

  const retry = useCallback(() => {
    setState({ status: 'loading' })
    setAttempt((count) => count + 1)
  }, [])

  return { ...state, retry }
}

export function useNoticeList() {
  const { i18n } = useTranslation()
  const language = i18n.resolvedLanguage
  const load = useCallback(async () => {
    const resident = await getCurrentResident(language)
    const notices = await listNotices(resident?.neighbourhoodId)
    return { notices, resident }
  }, [language])
  return useLoaded(load)
}

export function useNotice(id) {
  const { i18n } = useTranslation()
  const language = i18n.resolvedLanguage
  const load = useCallback(async () => {
    const [details, resident] = await Promise.all([getNotice(id), getCurrentResident(language)])
    return { ...details, resident }
  }, [id, language])
  return useLoaded(load)
}
