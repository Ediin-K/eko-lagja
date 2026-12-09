import { useId } from 'react'
import PageBand from '../common/layout/PageBand'
import { cx } from '../common/cx'
import styles from './AuthForm.module.css'

export function Page({ title, lead, children }) {
  return (
    <>
      <title>{title}</title>
      <PageBand>
        <div className="wrap">
          <h1 className={cx(styles.heading, 'rise')} tabIndex={-1}>
            {title}
          </h1>
          <p className={cx(styles.lead, 'rise')} style={{ '--delay': 1 }}>
            <span>{lead}</span>
          </p>
        </div>
      </PageBand>
      <div className={cx('wrap', styles.content)}>{children}</div>
    </>
  )
}

export function Card({ onSubmit, banner, children }) {
  return (
    <form className={cx(styles.card, 'rise')} style={{ '--delay': 2 }} onSubmit={onSubmit} noValidate>
      <div role="alert" className={styles.banner}>
        {banner}
      </div>
      {children}
    </form>
  )
}

export function Field({ label, hint, problem, children }) {
  const id = useId()
  const hintId = `${id}-hint`
  const problemId = `${id}-problem`
  const describedBy = [hint && hintId, problem && problemId].filter(Boolean).join(' ') || undefined
  return (
    <div className={styles.field}>
      <label className={styles.label} htmlFor={id}>
        {label}
      </label>
      {children({
        id,
        className: styles.input,
        'aria-describedby': describedBy,
        'aria-invalid': Boolean(problem),
      })}
      {hint && (
        <p id={hintId} className={styles.hint}>
          {hint}
        </p>
      )}
      {problem && (
        <p id={problemId} className={styles.problem}>
          {problem}
        </p>
      )}
    </div>
  )
}

export function SubmitButton({ busy, children }) {
  return (
    <button type="submit" className={styles.button} disabled={busy} aria-busy={busy}>
      {children}
    </button>
  )
}

export function Switch({ children }) {
  return <p className={styles.switch}>{children}</p>
}
