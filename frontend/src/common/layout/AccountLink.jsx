import { useTranslation } from 'react-i18next'
import { NavLink } from 'react-router-dom'
import Icon from '../icons/Icon'
import styles from './SettingsLink.module.css'

export default function AccountLink() {
  const { t } = useTranslation('auth')

  return (
    <NavLink to="/login" className={styles.link} aria-label={t('account.login')}>
      <Icon name="person" />
    </NavLink>
  )
}
