import { useCallback, useEffect, useState } from 'react'
import { getComplaint, getComplaintCategories, getDepartments, listComplaints } from './complaintsApi'

function problemOf(error) {
  if (error?.status === 403) return 'notAllowed'
  if (error?.status === 404 || error?.status === 400) return 'notFound'
  return 'failed'
}

function namesById(categories) {
  return Object.fromEntries(categories.map((category) => [category.id, category.name]))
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

export function useComplaintList(filter, page) {
  const load = useCallback(
    () =>
      Promise.all([
        listComplaints({ status: filter === 'ALL' ? undefined : filter, page: page - 1 }),
        getComplaintCategories(),
      ]).then(([result, categories]) => ({
        result,
        shownFilter: filter,
        shownPage: page,
        categoryNames: namesById(categories),
      })),
    [filter, page],
  )
  return useLoaded(load)
}

export function useComplaint(id) {
  const load = useCallback(
    () =>
      Promise.all([getComplaint(id), getComplaintCategories()]).then(([complaint, categories]) => ({
        complaint,
        categoryNames: namesById(categories),
      })),
    [id],
  )
  return useLoaded(load)
}

export function useCategoryAdmin() {
  const load = useCallback(
    () =>
      Promise.all([getComplaintCategories(), getDepartments()]).then(([categories, departments]) => ({
        categories,
        departments,
      })),
    [],
  )
  return useLoaded(load)
}
