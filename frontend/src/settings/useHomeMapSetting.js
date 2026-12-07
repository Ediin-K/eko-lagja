import { useEffect, useRef, useState } from 'react'
import { homeMapChoice, turnHomeMapOff, turnHomeMapOn, watchLocationPermission } from '../common/map/homeMap'

export function useHomeMapSetting() {
  const [on, setOn] = useState(() => homeMapChoice() === 'on')
  const [locating, setLocating] = useState(false)
  const [problem, setProblem] = useState(null)
  const [permission, setPermission] = useState(null)
  const requestRef = useRef(0)

  useEffect(() => watchLocationPermission(setPermission), [])

  function enable() {
    const request = ++requestRef.current
    setOn(true)
    setLocating(true)
    setProblem(null)
    turnHomeMapOn()
      .then(() => {
        if (request !== requestRef.current) return
        setLocating(false)
        setPermission((state) => (state === 'unknown' ? state : 'granted'))
      })
      .catch((reason) => {
        if (request !== requestRef.current) return
        setLocating(false)
        setOn(false)
        setProblem(reason)
      })
  }

  function disable() {
    requestRef.current += 1
    turnHomeMapOff()
    setOn(false)
    setLocating(false)
    setProblem(null)
  }

  return { on, locating, problem, permission, enable, disable }
}
