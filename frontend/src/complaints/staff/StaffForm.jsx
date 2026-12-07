import { useId } from 'react'
import { useTranslation } from 'react-i18next'
import { cx } from '../../common/cx'
import { formatNumber } from '../../common/format'
import Icon from '../../common/icons/Icon'
import form from '../report/ReportProblem.module.css'
import { describedBy } from './staffRules'
import styles from './Staff.module.css'

const SHOW_COUNT_FROM = 0.8

export function ProblemText({ id, children }) {
  return (
    <p id={id} className={form.problem}>
      <Icon name="error" size={18} />
      <span>{children}</span>
    </p>
  )
}

export function TextArea({ name, label, hint, value, max, problem, required = false, rows = 4, onChange }) {
  const { t, i18n } = useTranslation('complaints')
  const language = i18n.resolvedLanguage
  const id = useId()
  const hintId = `${id}-hint`
  const problemId = `${id}-problem`
  const countId = `${id}-count`
  const used = value.trim().length
  const showCount = used >= max * SHOW_COUNT_FROM

  return (
    <div className={cx(form.field, problem && form.fieldInvalid)}>
      <label htmlFor={id} className={styles.label}>
        {label}
      </label>
      {hint && (
        <p id={hintId} className={form.hint}>
          {hint}
        </p>
      )}
      {problem && <ProblemText id={problemId}>{problem}</ProblemText>}
      <textarea
        id={id}
        name={name}
        className={cx(form.control, styles.textarea)}
        rows={rows}
        value={value}
        onChange={(event) => onChange(event.target.value)}
        aria-required={required || undefined}
        aria-invalid={problem ? 'true' : undefined}
        aria-describedby={describedBy(problem && problemId, hint && hintId, showCount && countId)}
      />
      {showCount && (
        <p id={countId} className={cx(form.count, used > max && form.countOver)}>
          {t('staff.count', { used: formatNumber(used, language), max: formatNumber(max, language) })}
        </p>
      )}
    </div>
  )
}

export function FormFoot({ sending, label, formKey, done, secondary = false }) {
  const { t } = useTranslation('complaints')
  return (
    <div className={styles.foot}>
      <div role="alert">
        {formKey && (
          <p className={form.formProblem}>
            <Icon name="error" />
            <span>{t(`staff.errors.${formKey}`, { defaultValue: t('staff.errors.unknown') })}</span>
          </p>
        )}
      </div>
      <p role="status" className={done ? styles.done : 'sr-only'}>
        {done && <Icon name="check" size={20} />}
        <span>{sending ? t('staff.sending') : done}</span>
      </p>
      <button type="submit" className={cx(styles.submit, secondary && styles.secondary)} aria-disabled={sending || undefined}>
        {sending ? t('staff.sending') : label}
      </button>
    </div>
  )
}
