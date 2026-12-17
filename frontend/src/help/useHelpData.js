import { useCallback, useEffect, useState } from 'react'

export function useHelpData(load) {
  const [result, setResult] = useState(null)
  const [revision, setRevision] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    load(controller.signal)
      .then((data) => {
        if (!controller.signal.aborted) setResult({ load, revision, data })
      })
      .catch((error) => {
        if (!controller.signal.aborted) setResult({ load, revision, error })
      })
    return () => controller.abort()
  }, [load, revision])

  const current = result?.load === load && result.revision === revision ? result : null
  const reload = useCallback(() => setRevision((value) => value + 1), [])
  return { data: current?.data, error: current?.error, loading: !current, reload }
}
