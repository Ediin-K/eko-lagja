import { useEffect, useId, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { cx } from '../../common/cx'
import { formatNumber } from '../../common/format'
import Icon from '../../common/icons/Icon'
import { submitComplaint, uploadComplaintPhoto } from '../complaintsApi'
import {
  checkComplaint,
  checkField,
  EMPTY_COMPLAINT,
  failureOf,
  firstProblemField,
  LIMITS,
  toSubmitRequest,
} from './complaintForm'
import LocationPicker from './LocationPicker'
import PhotoPicker from './PhotoPicker'
import { usePhotoSelection } from './usePhotoSelection'
import styles from './ReportProblem.module.css'

const SHOW_COUNT_FROM = 0.8

function ids(...parts) {
  return parts.filter(Boolean).join(' ') || undefined
}

function focusField(form, field) {
  const control = form?.elements.namedItem(field)
  if (control instanceof RadioNodeList) {
    ;([...control].find((input) => input.checked) ?? control[0])?.focus()
  } else {
    control?.focus()
  }
}

function ProblemText({ id, children }) {
  return (
    <p id={id} className={styles.problem}>
      <Icon name="error" size={18} />
      <span>{children}</span>
    </p>
  )
}

function TextField({ field, label, hint, multiline = false, value, problem, onChange }) {
  const { t, i18n } = useTranslation('complaints')
  const language = i18n.resolvedLanguage
  const id = useId()
  const hintId = `${id}-hint`
  const problemId = `${id}-problem`
  const countId = `${id}-count`
  const max = LIMITS[field]
  const used = value.trim().length
  const showCount = used >= max * SHOW_COUNT_FROM
  const Control = multiline ? 'textarea' : 'input'

  return (
    <div className={cx(styles.field, problem && styles.fieldInvalid)}>
      <label htmlFor={id} className={styles.label}>
        {label}
      </label>
      <p id={hintId} className={styles.hint}>
        {hint}
      </p>
      {problem && (
        <ProblemText id={problemId}>
          {t(`report.errors.${field}.${problem}`, {
            max: formatNumber(max, language),
            defaultValue: t('report.errors.unknown'),
          })}
        </ProblemText>
      )}
      <Control
        id={id}
        name={field}
        className={cx(styles.control, multiline && styles.textarea)}
        type={multiline ? undefined : 'text'}
        rows={multiline ? 6 : undefined}
        autoComplete="off"
        value={value}
        onChange={(event) => onChange(field, event.target.value)}
        aria-required="true"
        aria-invalid={problem ? 'true' : undefined}
        aria-describedby={ids(problem && problemId, hintId, showCount && countId)}
      />
      {showCount && (
        <p id={countId} className={cx(styles.count, used > max && styles.countOver)}>
          {t('report.count', { used: formatNumber(used, language), max: formatNumber(max, language) })}
        </p>
      )}
    </div>
  )
}

function CategoryField({ categories, value, problem, onChange }) {
  const { t } = useTranslation('complaints')
  const id = useId()
  const hintId = `${id}-hint`
  const problemId = `${id}-problem`

  return (
    <fieldset className={cx(styles.field, problem && styles.fieldInvalid)} aria-describedby={hintId}>
      <legend className={styles.label}>{t('report.category')}</legend>
      <p id={hintId} className={styles.hint}>
        {t('report.categoryHint')}
      </p>
      {problem && (
        <ProblemText id={problemId}>
          {t(`report.errors.categoryId.${problem}`, { defaultValue: t('report.errors.unknown') })}
        </ProblemText>
      )}
      <div className={styles.options}>
        {categories.map((category) => {
          const nameId = `${id}-${category.id}-name`
          const descriptionId = `${id}-${category.id}-description`
          return (
            <label key={category.id} className={styles.option}>
              <input
                type="radio"
                name="categoryId"
                value={category.id}
                checked={value === category.id}
                onChange={() => onChange('categoryId', category.id)}
                aria-labelledby={nameId}
                aria-describedby={ids(problem && problemId, descriptionId)}
              />
              <span className={styles.radio} aria-hidden="true" />
              <span className={styles.optionText}>
                <span id={nameId} className={styles.optionName} lang="sq">
                  {category.name}
                </span>
                <span id={descriptionId} className={styles.optionDescription} lang="sq">
                  {category.description}
                </span>
              </span>
            </label>
          )
        })}
      </div>
    </fieldset>
  )
}

export default function ReportForm({ categories, resident, onSent }) {
  const { t, i18n } = useTranslation('complaints')
  const language = i18n.resolvedLanguage
  const [values, setValues] = useState(EMPTY_COMPLAINT)
  const [problems, setProblems] = useState({})
  const [formKey, setFormKey] = useState(null)
  const [sending, setSending] = useState(false)
  const [uploading, setUploading] = useState(null)
  const selection = usePhotoSelection()
  const [focusRequest, setFocusRequest] = useState(null)
  const formRef = useRef(null)

  useEffect(() => {
    if (focusRequest) focusField(formRef.current, focusRequest.field)
  }, [focusRequest])

  function change(field, value) {
    setValues((current) => ({ ...current, [field]: value }))
    setProblems((current) => (current[field] ? { ...current, [field]: checkField(field, value) } : current))
  }

  async function submit(event) {
    event.preventDefault()
    if (sending) return
    const found = checkComplaint(values)
    setFormKey(null)
    setProblems(found)
    const first = firstProblemField(found)
    if (first) {
      setFocusRequest({ field: first })
      return
    }
    setSending(true)
    try {
      const created = await submitComplaint(toSubmitRequest(values, resident?.neighbourhoodId ?? null))
      let failed = 0
      for (const [index, photo] of selection.photos.entries()) {
        setUploading({ done: index + 1, total: selection.photos.length })
        try {
          await uploadComplaintPhoto(created.id, photo.file)
        } catch {
          failed += 1
        }
      }
      onSent(created.id, failed, {
        title: values.title.trim(),
        category: categories.find((category) => category.id === values.categoryId)?.name,
        address: values.address.trim(),
        neighbourhood: resident?.neighbourhood ?? null,
        photos: selection.photos.length - failed,
      })
    } catch (error) {
      const failure = failureOf(error)
      setSending(false)
      setUploading(null)
      if (failure.problems) {
        setProblems(failure.problems)
        setFocusRequest({ field: firstProblemField(failure.problems) })
      } else {
        setFormKey(failure.formKey)
      }
    }
  }

  return (
    <form ref={formRef} className={cx(styles.card, styles.form, 'rise')} style={{ '--delay': 2 }} onSubmit={submit} noValidate>
      <p className={styles.required}>{t('report.allRequired')}</p>
      <CategoryField categories={categories} value={values.categoryId} problem={problems.categoryId} onChange={change} />
      <TextField
        field="title"
        label={t('report.titleLabel')}
        hint={t('report.titleHint')}
        value={values.title}
        problem={problems.title}
        onChange={change}
      />
      <TextField
        field="description"
        label={t('report.description')}
        hint={t('report.descriptionHint')}
        multiline
        value={values.description}
        problem={problems.description}
        onChange={change}
      />
      <div className={styles.place}>
        <TextField
          field="address"
          label={t('report.address')}
          hint={t('report.addressHint')}
          value={values.address}
          problem={problems.address}
          onChange={change}
        />
        <LocationPicker value={values.location} onChange={(location) => change('location', location)} />
        {resident?.neighbourhood && (
          <p className={styles.neighbourhood}>
            <span className={styles.neighbourhoodIcon}>
              <Icon name="location_on" filled size={20} />
            </span>
            <span className={styles.neighbourhoodText}>
              <span className={styles.neighbourhoodLabel}>{t('report.neighbourhood')}</span>
              <strong>{resident.neighbourhood}</strong>
            </span>
          </p>
        )}
      </div>
      <PhotoPicker selection={selection} disabled={sending} />
      <div className={styles.foot}>
        <div role="alert">
          {formKey && (
            <p className={styles.formProblem}>
              <Icon name="error" />
              <span>{t(`report.${formKey}`, { defaultValue: t('report.errors.unknown') })}</span>
            </p>
          )}
        </div>
        <p role="status" className="sr-only">
          {uploading
            ? t('photos.uploading', { done: formatNumber(uploading.done, language), total: formatNumber(uploading.total, language) })
            : sending
              ? t('report.sending')
              : ''}
        </p>
        <p className={styles.privacy}>{t('report.privacy')}</p>
        <button type="submit" className={styles.send} aria-disabled={sending || undefined}>
          {uploading
            ? t('photos.uploading', { done: formatNumber(uploading.done, language), total: formatNumber(uploading.total, language) })
            : sending
              ? t('report.sending')
              : t('report.send')}
        </button>
      </div>
    </form>
  )
}
