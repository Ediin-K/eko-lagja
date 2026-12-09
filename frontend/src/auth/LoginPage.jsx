import { useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { Aside, Card, Field, Page, SubmitButton, Switch } from './AuthForm'
import { afterLoginPath } from './afterLoginPath'
import { authApi } from './authApi'
import { saveSession, useSession } from './session'

const POINTS = ['report', 'schedule', 'notifications']

export default function LoginPage() {
  const { t } = useTranslation('auth')
  const session = useSession()
  const location = useLocation()
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  if (session) return <Navigate to={afterLoginPath(location)} replace />

  async function submit(event) {
    event.preventDefault()
    if (busy) return
    if (!email.trim() || !password) {
      setError(t('login.errors.MISSING'))
      return
    }
    setBusy(true)
    setError('')
    try {
      const result = await authApi.login({ email, password })
      saveSession(result)
      navigate(afterLoginPath(location), { replace: true })
    } catch (problem) {
      setError(t(`login.errors.${problem.code}`, { defaultValue: t('login.errors.OTHER') }))
      setBusy(false)
    }
  }

  return (
    <Page title={t('login.title')} lead={t('login.lead')} aside={<Aside title={t('login.aside.title')} points={POINTS.map((icon) => ({ icon, text: t(`login.aside.${icon}`) }))} />}>
      <Card onSubmit={submit} banner={error}>
        <Field label={t('fields.email')}>
          {(props) => (
            <input
              {...props}
              type="email"
              name="email"
              autoComplete="username"
              inputMode="email"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
            />
          )}
        </Field>
        <Field label={t('fields.password')}>
          {(props) => (
            <input
              {...props}
              type="password"
              name="password"
              autoComplete="current-password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
            />
          )}
        </Field>
        <SubmitButton busy={busy}>{t('login.submit')}</SubmitButton>
        <Switch>
          {t('login.noAccount')} <Link to="/register" state={location.state}>{t('login.toRegister')}</Link>
        </Switch>
      </Card>
    </Page>
  )
}
