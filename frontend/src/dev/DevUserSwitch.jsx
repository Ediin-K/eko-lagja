import { useEffect, useId, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import i18n from '../i18n'
import { readStubUser, saveStubUser, STUB_USERS } from './stubUsers'
import en from './texts/en.json'
import sq from './texts/sq.json'
import styles from './DevUserSwitch.module.css'

i18n.addResourceBundle('sq', 'dev', sq)
i18n.addResourceBundle('en', 'dev', en)

function describe(user, t) {
  if (user.key === 'environment') return t('environment')
  if (user.role === 'OFFICIAL') return `${user.name} · ${t(`departments.${user.departmentId}`)}`
  if (user.role === 'ADMINISTRATOR') return t('administrator')
  if (!user.role) return t('visitor')
  return user.name
}

export default function DevUserSwitch() {
  const { t } = useTranslation('dev')
  const [open, setOpen] = useState(false)
  const current = readStubUser()
  const panelId = useId()
  const titleId = useId()
  const rootRef = useRef(null)
  const buttonRef = useRef(null)
  const role = t(`roles.${current.role ?? 'VISITOR'}`)

  useEffect(() => {
    if (!open) return undefined
    function closeOnEscape(event) {
      if (event.key === 'Escape') {
        setOpen(false)
        buttonRef.current?.focus()
      }
    }
    function closeOutside(event) {
      if (!rootRef.current?.contains(event.target)) setOpen(false)
    }
    document.addEventListener('keydown', closeOnEscape)
    document.addEventListener('pointerdown', closeOutside)
    return () => {
      document.removeEventListener('keydown', closeOnEscape)
      document.removeEventListener('pointerdown', closeOutside)
    }
  }, [open])

  function choose(key) {
    if (key !== current.key) {
      saveStubUser(key)
      window.location.reload()
    } else {
      setOpen(false)
      buttonRef.current?.focus()
    }
  }

  return (
    <div ref={rootRef} className={styles.root}>
      {open && (
        <div id={panelId} role="group" aria-labelledby={titleId} className={styles.panel}>
          <h2 id={titleId} className={styles.title}>
            {t('title')}
          </h2>
          <p className={styles.hint}>{t('hint')}</p>
          <ul className={styles.list}>
            {STUB_USERS.map((user) => {
              const chosen = user.key === current.key
              return (
                <li key={user.key}>
                  <button
                    type="button"
                    className={styles.choice}
                    aria-pressed={chosen}
                    onClick={() => choose(user.key)}
                  >
                    <span className={styles.role}>{t(`roles.${user.role ?? 'VISITOR'}`)}</span>
                    <span className={styles.who}>{describe(user, t)}</span>
                  </button>
                </li>
              )
            })}
          </ul>
        </div>
      )}
      <button
        ref={buttonRef}
        type="button"
        className={styles.toggle}
        aria-expanded={open}
        aria-controls={open ? panelId : undefined}
        onClick={() => setOpen((value) => !value)}
      >
        <span className={styles.tag}>{t('tag')}</span>
        <span>{t('open', { who: role })}</span>
      </button>
    </div>
  )
}
