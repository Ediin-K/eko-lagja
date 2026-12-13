import { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

export function useDone() {
  const { key, state } = useLocation()

  useEffect(() => {
    window.history.replaceState({ ...window.history.state, usr: null }, '')
  }, [key])

  return state?.done ?? null
}
