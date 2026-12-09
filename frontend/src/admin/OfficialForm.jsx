import { useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Card, Field, SubmitButton } from '../auth/AuthForm'
import { adminApi } from './adminApi'
import { checkOfficial, EMPTY_OFFICIAL, FIELDS, failureOf, LIMITS, toOfficialRequest } from './officialRules'

export default function OfficialForm({ departments, onCreated }) {
  const { t } = useTranslation('admin')
  const [values, setValues] = useState(EMPTY_OFFICIAL)
  const [problems, setProblems] = useState({})
  const [banner, setBanner] = useState('')
  const [busy, setBusy] = useState(false)
  const formRef = useRef(null)

  function change(field, value) {
    setValues((current) => ({ ...current, [field]: value }))
    setProblems((current) => ({ ...current, [field]: undefined }))
  }

  function problemText(field) {
    const reason = problems[field]
    return reason
      ? t(`form.errors.${field}.${reason}`, { max: LIMITS[field], defaultValue: t('form.errors.invalid') })
      : ''
  }

  function show(found, message) {
    setProblems(found)
    setBanner(message)
    const first = FIELDS.find((field) => found[field])
    if (first) requestAnimationFrame(() => formRef.current?.querySelector(`[name="${first}"]`)?.focus())
  }

  async function submit(event) {
    event.preventDefault()
    if (busy) return
    setBanner('')
    const found = checkOfficial(values)
    if (Object.keys(found).length > 0) {
      show(found, t('form.check'))
      return
    }
    setProblems({})
    setBusy(true)
    try {
      const created = await adminApi.createOfficial(toOfficialRequest(values))
      setValues(EMPTY_OFFICIAL)
      onCreated(created)
    } catch (error) {
      const failure = failureOf(error)
      if (failure.problems) show(failure.problems, t('form.check'))
      else setBanner(t(`form.errors.${failure.banner}`))
    }
    setBusy(false)
  }

  return (
    <div ref={formRef}>
      <Card onSubmit={submit} banner={banner}>
        <Field label={t('form.fullName')} problem={problemText('fullName')}>
          {(props) => (
            <input
              {...props}
              type="text"
              name="fullName"
              autoComplete="off"
              value={values.fullName}
              onChange={(event) => change('fullName', event.target.value)}
            />
          )}
        </Field>
        <Field label={t('form.email')} problem={problemText('email')}>
          {(props) => (
            <input
              {...props}
              type="email"
              name="email"
              autoComplete="off"
              inputMode="email"
              value={values.email}
              onChange={(event) => change('email', event.target.value)}
            />
          )}
        </Field>
        <Field label={t('form.password')} hint={t('form.passwordHint')} problem={problemText('password')}>
          {(props) => (
            <input
              {...props}
              type="password"
              name="password"
              autoComplete="new-password"
              value={values.password}
              onChange={(event) => change('password', event.target.value)}
            />
          )}
        </Field>
        <Field label={t('form.department')} problem={problemText('departmentId')}>
          {(props) => (
            <select
              {...props}
              name="departmentId"
              value={values.departmentId}
              onChange={(event) => change('departmentId', event.target.value)}
            >
              <option value="">{t('form.chooseDepartment')}</option>
              {departments.map((department) => (
                <option key={department.id} value={department.id} lang="sq">
                  {department.name}
                </option>
              ))}
            </select>
          )}
        </Field>
        <SubmitButton busy={busy}>{busy ? t('form.saving') : t('form.submit')}</SubmitButton>
      </Card>
    </div>
  )
}
