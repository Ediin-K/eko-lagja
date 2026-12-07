import { useEffect, useId, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { cx } from '../../common/cx'
import { formatNumber } from '../../common/format'
import Icon from '../../common/icons/Icon'
import form from '../report/ReportProblem.module.css'
import { ProblemText, TextArea } from '../staff/StaffForm'
import staff from '../staff/Staff.module.css'
import { describedBy, focusControl } from '../staff/staffRules'
import { checkCategory, FIELDS, failureOf, LIMITS, toCategoryRequest } from './categoryRules'
import styles from './Categories.module.css'

const EMPTY = { name: '', description: '', departmentId: '' }

export default function CategoryForm({ category, departments, submitLabel, secondary, onSave, onSaved, onCancel }) {
  const { t, i18n } = useTranslation('complaints')
  const language = i18n.resolvedLanguage
  const id = useId()
  const [values, setValues] = useState(() =>
    category
      ? { name: category.name, description: category.description, departmentId: String(category.departmentId) }
      : EMPTY,
  )
  const [problems, setProblems] = useState({})
  const [formKey, setFormKey] = useState(null)
  const [sending, setSending] = useState(false)
  const [done, setDone] = useState(false)
  const [focusRequest, setFocusRequest] = useState(null)
  const formRef = useRef(null)
  const editing = Boolean(category)

  useEffect(() => {
    if (editing) focusControl(formRef.current, 'name')
  }, [editing])

  useEffect(() => {
    if (focusRequest) focusControl(formRef.current, focusRequest.field)
  }, [focusRequest])

  function change(field, value) {
    setValues((current) => ({ ...current, [field]: value }))
    setProblems((current) => ({ ...current, [field]: undefined }))
    setDone(false)
  }

  function show(found) {
    setProblems(found)
    setFocusRequest({ field: FIELDS.find((field) => found[field]) })
  }

  function problemText(field) {
    const reason = problems[field]
    if (!reason) return undefined
    return t(`categories.errors.${field}.${reason}`, {
      max: formatNumber(LIMITS[field] ?? 0, language),
      defaultValue: t('categories.errors.unknown'),
    })
  }

  async function submit(event) {
    event.preventDefault()
    if (sending) return
    setFormKey(null)
    setDone(false)
    const found = checkCategory(values)
    if (Object.keys(found).length > 0) {
      show(found)
      return
    }
    setProblems({})
    setSending(true)
    try {
      await onSave(toCategoryRequest(values))
    } catch (error) {
      const failure = failureOf(error)
      setSending(false)
      if (failure.problems) show(failure.problems)
      else setFormKey(failure.formKey)
      return
    }
    setSending(false)
    if (!editing) {
      setValues(EMPTY)
      setDone(true)
    }
    onSaved?.()
  }

  const nameProblem = problemText('name')
  const departmentProblem = problemText('departmentId')

  return (
    <form ref={formRef} className={staff.form} onSubmit={submit} noValidate>
      <div className={cx(form.field, nameProblem && form.fieldInvalid)}>
        <label htmlFor={`${id}-name`} className={staff.label}>
          {t('categories.name')}
        </label>
        <p id={`${id}-name-hint`} className={form.hint}>
          {t('categories.nameHint')}
        </p>
        {nameProblem && <ProblemText id={`${id}-name-problem`}>{nameProblem}</ProblemText>}
        <input
          id={`${id}-name`}
          name="name"
          type="text"
          lang="sq"
          autoComplete="off"
          className={form.control}
          value={values.name}
          onChange={(event) => change('name', event.target.value)}
          aria-required="true"
          aria-invalid={nameProblem ? 'true' : undefined}
          aria-describedby={describedBy(nameProblem && `${id}-name-problem`, `${id}-name-hint`)}
        />
      </div>
      <TextArea
        name="description"
        label={t('categories.description')}
        hint={t('categories.descriptionHint')}
        value={values.description}
        max={LIMITS.description}
        problem={problemText('description')}
        required
        rows={3}
        onChange={(value) => change('description', value)}
      />
      <div className={cx(form.field, departmentProblem && form.fieldInvalid)}>
        <label htmlFor={`${id}-department`} className={staff.label}>
          {t('categories.department')}
        </label>
        <p id={`${id}-department-hint`} className={form.hint}>
          {t(editing ? 'categories.departmentMoveHint' : 'categories.departmentHint')}
        </p>
        {departmentProblem && <ProblemText id={`${id}-department-problem`}>{departmentProblem}</ProblemText>}
        <select
          id={`${id}-department`}
          name="departmentId"
          className={cx(form.control, staff.select)}
          value={values.departmentId}
          onChange={(event) => change('departmentId', event.target.value)}
          aria-required="true"
          aria-invalid={departmentProblem ? 'true' : undefined}
          aria-describedby={describedBy(departmentProblem && `${id}-department-problem`, `${id}-department-hint`)}
        >
          <option value="">{t('categories.chooseDepartment')}</option>
          {departments.map((department) => (
            <option key={department.id} value={department.id} lang="sq">
              {department.name}
            </option>
          ))}
        </select>
      </div>
      <div className={staff.foot}>
        <div role="alert">
          {formKey && (
            <p className={form.formProblem}>
              <Icon name="error" />
              <span>{t(`categories.errors.${formKey}`)}</span>
            </p>
          )}
        </div>
        <p role="status" className={done ? staff.done : 'sr-only'}>
          {done && <Icon name="check" size={20} />}
          <span>{sending ? t('categories.saving') : done ? t('categories.added') : ''}</span>
        </p>
        <div className={styles.actions}>
          <button type="submit" className={cx(staff.submit, secondary && staff.secondary)} aria-disabled={sending || undefined}>
            {sending ? t('categories.saving') : submitLabel}
          </button>
          {onCancel && (
            <button type="button" className={cx(staff.submit, staff.secondary)} onClick={onCancel}>
              {t('categories.cancel')}
            </button>
          )}
        </div>
      </div>
    </form>
  )
}
