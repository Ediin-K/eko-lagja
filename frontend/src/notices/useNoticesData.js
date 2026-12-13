import { useCallback, useEffect, useState } from 'react'
import { useSession } from '../auth/session'
import { getNotice, listAllNotices, listNeighbourhoods, listNotices } from './noticesApi'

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

  const refresh = useCallback(() => load().then((data) => setState({ status: 'ready', ...data })), [load])

  return { ...state, retry, refresh }
}

async function neighbourhoodNames() {
  try {
    const neighbourhoods = await listNeighbourhoods()
    return Object.fromEntries(neighbourhoods.map(({ id, name }) => [id, name]))
  } catch {
    return {}
  }
}

export function useIsOfficial() {
  return useSession()?.user?.role === 'OFFICIAL'
}

export function useNoticeList() {
  const official = useIsOfficial()
  const neighbourhoodId = useSession()?.user?.neighbourhoodId ?? null
  const load = useCallback(async () => {
    const [notices, names] = await Promise.all([
      official ? listAllNotices() : listNotices(neighbourhoodId),
      neighbourhoodNames(),
    ])
    return { notices, place: { neighbourhoodId, names } }
  }, [official, neighbourhoodId])
  return useLoaded(load)
}

export function useNotice(id) {
  const neighbourhoodId = useSession()?.user?.neighbourhoodId ?? null
  const load = useCallback(async () => {
    const [details, names] = await Promise.all([getNotice(id), neighbourhoodNames()])
    return { ...details, place: { neighbourhoodId, names } }
  }, [id, neighbourhoodId])
  return useLoaded(load)
}

export function useNoticeForm(id) {
  const load = useCallback(async () => {
    const [details, neighbourhoods] = await Promise.all([id ? getNotice(id) : null, listNeighbourhoods()])
    return { notice: details?.notice ?? null, neighbourhoods }
  }, [id])
  return useLoaded(load)
}
