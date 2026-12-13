import { useId } from 'react'
import { useTranslation } from 'react-i18next'
import { cx } from '../../common/cx'
import { formatNumber } from '../../common/format'
import Icon from '../../common/icons/Icon'
import { LIMITS } from './noticeRules'
import styles from './NoticeForm.module.css'

const SHOW_COUNT_FROM = 0.8

function ids(...parts) {
  return parts.filter(Boolean).join(' ') || undefined
}

function Problem({ id, children }) {
  return (
    <p id={id} className={styles.problem}>
      <Icon name="error" size={18} />
      <span>{children}</span>
    </p>
  )
}

export function TextField({ name, label, hint, value, problem, rows, required = true, onChange }) {
  const { t, i18n } = useTranslation('notices')
  const id = useId()
  const max = LIMITS[name]
  const used = value.trim().length
  const showCount = used >= max * SHOW_COUNT_FROM
  const Control = rows ? 'textarea' : 'input'

  return (
    <div className={cx(styles.field, problem && styles.fieldInvalid)}>
      <label htmlFor={id} className={styles.label}>
        {label}
      </label>
      <p id={`${id}-hint`} className={styles.hint}>
        {hint}
      </p>
      {problem && <Problem id={`${id}-problem`}>{problem}</Problem>}
      <Control
        id={id}
        name={name}
        type={rows ? undefined : 'text'}
        rows={rows}
        autoComplete="off"
        className={cx(styles.control, rows && styles.textarea)}
        value={value}
        onChange={(event) => onChange(name, event.target.value)}
        aria-required={required || undefined}
        aria-invalid={problem ? 'true' : undefined}
        aria-describedby={ids(problem && `${id}-problem`, `${id}-hint`, showCount && `${id}-count`)}
      />
      {showCount && (
        <p id={`${id}-count`} className={cx(styles.count, used > max && styles.countOver)}>
          {t('form.count', {
            used: formatNumber(used, i18n.resolvedLanguage),
            max: formatNumber(max, i18n.resolvedLanguage),
          })}
        </p>
      )}
    </div>
  )
}

export function DateField({ name, label, hint, value, min, problem, onChange }) {
  const id = useId()
  return (
    <div className={cx(styles.field, problem && styles.fieldInvalid)}>
      <label htmlFor={id} className={styles.label}>
        {label}
      </label>
      <p id={`${id}-hint`} className={styles.hint}>
        {hint}
      </p>
      {problem && <Problem id={`${id}-problem`}>{problem}</Problem>}
      <input
        id={id}
        name={name}
        type="date"
        min={min}
        className={cx(styles.control, styles.date)}
        value={value}
        onChange={(event) => onChange(name, event.target.value)}
        required
        aria-invalid={problem ? 'true' : undefined}
        aria-describedby={ids(problem && `${id}-problem`, `${id}-hint`)}
      />
    </div>
  )
}

export function ScopeField({ scope, neighbourhoodIds, neighbourhoods, problem, onScope, onNeighbourhoods }) {
  const { t } = useTranslation('notices')
  const id = useId()

  function toggle(neighbourhoodId, checked) {
    onNeighbourhoods(
      checked ? [...neighbourhoodIds, neighbourhoodId] : neighbourhoodIds.filter((other) => other !== neighbourhoodId),
    )
  }

  return (
    <fieldset className={styles.field}>
      <legend className={styles.label}>{t('form.scope')}</legend>
      <div className={styles.options}>
        {['municipality', 'neighbourhoods'].map((option) => (
          <label key={option} className={styles.option}>
            <input
              type="radio"
              name="scope"
              value={option}
              checked={scope === option}
              onChange={() => onScope(option)}
            />
            <span className={styles.optionName}>
              {t(option === 'municipality' ? 'form.scopeMunicipality' : 'form.scopeNeighbourhoods')}
            </span>
          </label>
        ))}
      </div>
      {scope === 'neighbourhoods' && (
        <fieldset
          className={cx(styles.field, styles.nested, problem && styles.fieldInvalid)}
          aria-describedby={problem ? `${id}-problem` : undefined}
        >
          <legend className={styles.sublabel}>{t('form.neighbourhoods')}</legend>
          {problem && <Problem id={`${id}-problem`}>{problem}</Problem>}
          <div className={styles.checks}>
            {neighbourhoods.map((neighbourhood) => (
              <label key={neighbourhood.id} className={styles.option}>
                <input
                  type="checkbox"
                  name="neighbourhoodIds"
                  value={neighbourhood.id}
                  checked={neighbourhoodIds.includes(neighbourhood.id)}
                  onChange={(event) => toggle(neighbourhood.id, event.target.checked)}
                />
                <span className={styles.optionName} lang="sq">
                  {neighbourhood.name}
                </span>
              </label>
            ))}
          </div>
        </fieldset>
      )}
    </fieldset>
  )
}

export function CheckField({ name, label, hint, checked, onChange }) {
  const id = useId()
  return (
    <label className={styles.option}>
      <input
        type="checkbox"
        name={name}
        checked={checked}
        onChange={(event) => onChange(name, event.target.checked)}
        aria-labelledby={`${id}-name`}
        aria-describedby={`${id}-hint`}
      />
      <span className={styles.optionText}>
        <span id={`${id}-name`} className={styles.optionName}>
          {label}
        </span>
        <span id={`${id}-hint`} className={styles.hint}>
          {hint}
        </span>
      </span>
    </label>
  )
}
