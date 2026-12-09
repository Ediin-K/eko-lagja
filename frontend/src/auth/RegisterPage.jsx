import { useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { Aside, Card, Field, Page, SubmitButton, Switch } from './AuthForm'
import { afterLoginPath } from './afterLoginPath'
import { authApi } from './authApi'
import { saveSession, useSession } from './session'

const POINTS = ['report', 'lock', 'notifications']

export default function RegisterPage() {
  const { t } = useTranslation('auth')
  const session = useSession()
  const location = useLocation()
  const navigate = useNavigate()
  const [fullName, setFullName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [neighbourhoodId, setNeighbourhoodId] = useState('')
  const [neighbourhoods, setNeighbourhoods] = useState([])
  const [loadFailed, setLoadFailed] = useState(false)
  const [busy, setBusy] = useState(false)
  const [banner, setBanner] = useState('')
  const [problems, setProblems] = useState({})

  useEffect(() => {
    let active = true
    authApi
      .neighbourhoods()
      .then((items) => active && setNeighbourhoods(items))
      .catch(() => active && setLoadFailed(true))
    return () => {
      active = false
    }
  }, [])

  if (session) return <Navigate to={afterLoginPath(location)} replace />

  function problemText(field) {
    const reason = problems[field]
    return reason ? t(`register.errors.${field}.${reason}`, { defaultValue: t('register.errors.INVALID') }) : ''
  }

  async function submit(event) {
    event.preventDefault()
    if (busy) return
    setBusy(true)
    setBanner('')
    setProblems({})
    try {
      const result = await authApi.register({
        fullName,
        email,
        password,
        neighbourhoodId: neighbourhoodId ? Number(neighbourhoodId) : null,
      })
      saveSession(result)
      navigate(afterLoginPath(location), { replace: true })
    } catch (problem) {
      if (problem.code === 'INVALID_REGISTRATION' && problem.field) {
        setProblems({ [problem.field]: problem.reason })
        setBanner(t('register.errors.CHECK'))
      } else if (problem.code === 'EMAIL_TAKEN') {
        setProblems({ email: 'TAKEN' })
        setBanner(t('register.errors.CHECK'))
      } else {
        setBanner(t('register.errors.OTHER'))
      }
      setBusy(false)
    }
  }

  return (
    <Page title={t('register.title')} lead={t('register.lead')} aside={<Aside title={t('register.aside.title')} points={POINTS.map((icon) => ({ icon, text: t(`register.aside.${icon}`) }))} />}>
      <Card onSubmit={submit} banner={banner}>
        <Field label={t('fields.fullName')} problem={problemText('fullName')}>
          {(props) => (
            <input
              {...props}
              type="text"
              name="name"
              autoComplete="name"
              value={fullName}
              onChange={(event) => setFullName(event.target.value)}
            />
          )}
        </Field>
        <Field label={t('fields.email')} problem={problemText('email')}>
          {(props) => (
            <input
              {...props}
              type="email"
              name="email"
              autoComplete="email"
              inputMode="email"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
            />
          )}
        </Field>
        <Field label={t('fields.password')} hint={t('register.passwordHint')} problem={problemText('password')}>
          {(props) => (
            <input
              {...props}
              type="password"
              name="new-password"
              autoComplete="new-password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
            />
          )}
        </Field>
        <Field
          label={t('fields.neighbourhood')}
          hint={loadFailed ? t('register.neighbourhoodsFailed') : undefined}
          problem={problemText('neighbourhoodId')}
        >
          {(props) => (
            <select
              {...props}
              name="neighbourhood"
              value={neighbourhoodId}
              onChange={(event) => setNeighbourhoodId(event.target.value)}
            >
              <option value="">{t('register.choose')}</option>
              {neighbourhoods.map((item) => (
                <option key={item.id} value={item.id}>
                  {item.name}
                </option>
              ))}
            </select>
          )}
        </Field>
        <SubmitButton busy={busy}>{t('register.submit')}</SubmitButton>
        <Switch>
          {t('register.haveAccount')} <Link to="/login" state={location.state}>{t('register.toLogin')}</Link>
        </Switch>
      </Card>
    </Page>
  )
}
