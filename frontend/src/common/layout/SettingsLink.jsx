import { useTranslation } from 'react-i18next'
import { NavLink } from 'react-router-dom'
import Icon from '../icons/Icon'
import styles from './SettingsLink.module.css'

export default function SettingsLink() {
  const { t } = useTranslation('common')

  return (
    <NavLink to="/settings" className={styles.link} aria-label={t('settings')}>
      <Icon name="settings" />
    </NavLink>
  )
}
