import { useCallback, useEffect, useRef } from 'react'
import { useSearchParams } from 'react-router-dom'

export const FILTERS = ['ALL', 'RECEIVED', 'IN_PROGRESS', 'RESOLVED', 'REJECTED']

export function useListPosition() {
  const [params, setParams] = useSearchParams()
  const status = params.get('status')
  const filter = FILTERS.includes(status) ? status : 'ALL'
  const number = Number(params.get('page'))
  const page = Number.isSafeInteger(number) && number > 1 ? number : 1

  const show = useCallback(
    (nextFilter, nextPage, options) => {
      const next = {}
      if (nextFilter !== 'ALL') next.status = nextFilter
      if (nextPage > 1) next.page = String(nextPage)
      setParams(next, options)
    },
    [setParams],
  )

  return { filter, page, show }
}

export function usePageOfList(list, { filter, page, show }) {
  const headingRef = useRef(null)
  const moved = useRef(false)
  const { status, result, shownFilter, shownPage } = list
  const current = status === 'ready' && shownFilter === filter && shownPage === page
  const lastPage = current ? Math.max(result.totalPages, 1) : null

  useEffect(() => {
    if (lastPage !== null && page > lastPage) show(filter, lastPage, { replace: true })
  }, [lastPage, page, filter, show])

  useEffect(() => {
    if (!current || !moved.current) return
    moved.current = false
    headingRef.current?.focus({ preventScroll: true })
    headingRef.current?.scrollIntoView({ block: 'center' })
  }, [current, shownPage])

  function goTo(nextPage) {
    moved.current = true
    show(filter, nextPage)
  }

  return { headingRef, busy: status === 'ready' && !current, goTo }
}
