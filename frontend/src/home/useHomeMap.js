import { useEffect, useRef, useState } from 'react'
import {
  findHomePosition,
  homeMapChoice,
  lastHomePosition,
  turnHomeMapOff,
  turnHomeMapOn,
  watchLocationPermission,
} from '../common/map/homeMap'

export function useHomeMap() {
  const [position, setPosition] = useState(lastHomePosition)
  const [question, setQuestion] = useState(() =>
    homeMapChoice() === null && navigator.geolocation ? 'asking' : null,
  )
  const [problem, setProblem] = useState(null)
  const aliveRef = useRef(true)

  useEffect(() => {
    aliveRef.current = true
    let stop = () => {}
    if (homeMapChoice() === 'on') {
      let looked = false
      stop = watchLocationPermission((state) => {
        if (state === 'denied') setPosition(null)
        if (state !== 'granted' || looked || lastHomePosition()) return
        looked = true
        findHomePosition()
          .then((point) => {
            if (aliveRef.current && homeMapChoice() === 'on') setPosition(point)
          })
          .catch(() => {})
      })
    }
    return () => {
      aliveRef.current = false
      stop()
    }
  }, [])

  function accept() {
    setQuestion('locating')
    turnHomeMapOn()
      .then((point) => {
        if (!aliveRef.current) return
        setPosition(point)
        setQuestion('shown')
      })
      .catch((reason) => {
        if (!aliveRef.current) return
        setProblem(reason)
        setQuestion('failed')
      })
  }

  function decline() {
    turnHomeMapOff()
    setQuestion('declined')
  }

  function dismiss() {
    setQuestion('declined')
  }

  return { position, question, problem, accept, decline, dismiss }
}
