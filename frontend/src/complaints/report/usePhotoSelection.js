import { useCallback, useEffect, useRef, useState } from 'react'
import { checkPhoto, PHOTO_LIMITS } from './photoRules'

let nextKey = 0

export function usePhotoSelection() {
  const [photos, setPhotos] = useState([])
  const [rejected, setRejected] = useState([])
  const latest = useRef(photos)

  useEffect(() => {
    latest.current = photos
  }, [photos])

  useEffect(
    () => () => {
      latest.current.forEach((photo) => URL.revokeObjectURL(photo.url))
    },
    [],
  )

  const add = useCallback(
    (files) => {
      const problems = []
      const accepted = []
      let room = PHOTO_LIMITS.max - photos.length
      for (const file of files) {
        const reason = checkPhoto(file)
        if (reason) {
          problems.push({ name: file.name, reason })
        } else if (room <= 0) {
          problems.push({ name: file.name, reason: 'LIMIT_REACHED' })
        } else {
          room -= 1
          accepted.push({ key: (nextKey += 1), file, url: URL.createObjectURL(file) })
        }
      }
      setRejected(problems)
      if (accepted.length > 0) setPhotos((current) => [...current, ...accepted])
    },
    [photos.length],
  )

  const remove = useCallback((key) => {
    setRejected([])
    setPhotos((current) => {
      const gone = current.find((photo) => photo.key === key)
      if (gone) URL.revokeObjectURL(gone.url)
      return current.filter((photo) => photo.key !== key)
    })
  }, [])

  return { photos, rejected, add, remove }
}
