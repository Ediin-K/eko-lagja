import { useId, useSyncExternalStore } from 'react'
import { useTranslation } from 'react-i18next'
import { clearSession, useSession } from '../auth/session'
import { Link } from 'react-router-dom'
import { cx } from '../common/cx'
import PageBand from '../common/layout/PageBand'
import { applyTheme, followDeviceTheme, subscribeTheme, themePreference } from '../common/theme'
import { SUPPORTED_LANGUAGES } from '../i18n'
import { useHomeMapSetting } from './useHomeMapSetting'
import styles from './SettingsPage.module.css'

const THEMES = ['light', 'dark', 'system']

function Choices({ legend, name, options, value, onChange }) {
  return (
    <fieldset className={styles.fieldset}>
      <legend className={styles.title}>{legend}</legend>
      <div className={styles.options}>
        {options.map((option) => (
          <label key={option.value} className={styles.option}>
            <input
              type="radio"
              name={name}
              value={option.value}
              checked={value === option.value}
              onChange={() => onChange(option.value)}
            />
            <span lang={option.lang}>{option.label}</span>
          </label>
        ))}
      </div>
    </fieldset>
  )
}

function HomeMapSetting() {
  const { t } = useTranslation('settings')
  const titleId = useId()
  const hintId = useId()
  const { on, locating, problem, permission, enable, disable } = useHomeMapSetting()
  const blocked = permission === 'denied'
  const notYetAllowed = on && !locating && permission === 'prompt'
  const cannotRestore = on && !locating && permission === 'unknown'

  let status = ''
  if (locating) status = t('map.locating')
  else if (on && permission === 'granted') status = t('map.isOn')

  return (
    <section className={styles.card} aria-labelledby={titleId}>
      <h2 id={titleId} className={styles.title}>
        {t('map.title')}
      </h2>
      <p id={hintId} className={styles.hint}>
        {t('map.hint')}
      </p>
      <label className={styles.option}>
        <input
          type="checkbox"
          checked={on}
          onChange={(event) => (event.target.checked ? enable() : disable())}
          aria-describedby={hintId}
        />
        <span>{t('map.show')}</span>
      </label>
      <p role="status" className={styles.hint}>
        {status}
      </p>
      <div role="alert">
        {blocked && <p className={styles.problem}>{t('map.blocked')}</p>}
        {!blocked && problem && <p className={styles.problem}>{t(`map.errors.${problem}`)}</p>}
      </div>
      {notYetAllowed && (
        <>
          <p className={styles.hint}>{t('map.notAllowedYet')}</p>
          <button type="button" className={styles.button} onClick={enable}>
            {t('map.allow')}
          </button>
        </>
      )}
      {cannotRestore && <p className={styles.hint}>{t('map.cannotRestore')}</p>}
    </section>
  )
}

function AccountSetting() {
  const { t } = useTranslation('auth')
  const session = useSession()
  const titleId = useId()

  return (
    <section className={cx(styles.card, 'rise')} style={{ '--delay': 2 }} aria-labelledby={titleId}>
      <h2 id={titleId} className={styles.title}>
        {t('account.title')}
      </h2>
      {session ? (
        <>
          <p className={styles.hint}>
            {t('account.signedInAs', { name: session.user.fullName ?? session.user.email })}{' '}
            {t(`account.role.${session.user.role}`)}
          </p>
          {session.user.role === 'ADMINISTRATOR' && (
            <Link className={styles.button} to="/admin/officials">
              {t('account.manageOfficials')}
            </Link>
          )}
          <button type="button" className={styles.button} onClick={clearSession}>
            {t('account.logout')}
          </button>
        </>
      ) : (
        <>
          <p className={styles.hint}>{t('account.visitor')}</p>
          <Link className={styles.button} to="/login">
            {t('account.login')}
          </Link>
        </>
      )}
    </section>
  )
}

export default function SettingsPage() {
  const { t, i18n } = useTranslation('settings')
  const theme = useSyncExternalStore(subscribeTheme, themePreference)
  const privacyId = useId()
  const title = t('title')

  function chooseTheme(next) {
    if (next === 'system') followDeviceTheme()
    else applyTheme(next)
  }

  return (
    <>
      <title>{t('common:pageTitle', { page: title })}</title>
      <PageBand>
        <div className="wrap">
          <h1 className={cx(styles.heading, 'rise')} tabIndex={-1}>
            {title}
          </h1>
          <p className={cx(styles.lead, 'rise')} style={{ '--delay': 1 }}>
            <span>{t('lead')}</span>
          </p>
        </div>
      </PageBand>
      <div className={cx('wrap', styles.content)}>
        <AccountSetting />
        <section className={cx(styles.card, 'rise')} style={{ '--delay': 2 }}>
          <Choices
            legend={t('language')}
            name="language"
            options={SUPPORTED_LANGUAGES.map((language) => ({
              value: language,
              label: t(`languages.${language}`),
              lang: language,
            }))}
            value={i18n.resolvedLanguage}
            onChange={(language) => i18n.changeLanguage(language)}
          />
        </section>
        <section className={cx(styles.card, 'rise')} style={{ '--delay': 2 }}>
          <Choices
            legend={t('appearance')}
            name="theme"
            options={THEMES.map((value) => ({ value, label: t(`themes.${value}`) }))}
            value={theme}
            onChange={chooseTheme}
          />
        </section>
        <HomeMapSetting />
        <section className={cx(styles.card, 'rise')} style={{ '--delay': 3 }} aria-labelledby={privacyId}>
          <h2 id={privacyId} className={styles.title}>
            {t('privacy.title')}
          </h2>
          <ul className={styles.facts}>
            <li>{t('privacy.use')}</li>
            <li>{t('privacy.tiles')}</li>
            <li>{t('privacy.home')}</li>
            <li>{t('privacy.device')}</li>
          </ul>
        </section>
      </div>
    </>
  )
}
