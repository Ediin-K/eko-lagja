import { useTranslation } from 'react-i18next'
import { cx } from '../../common/cx'
import { formatNumber } from '../../common/format'
import Icon from '../../common/icons/Icon'
import styles from './MyComplaints.module.css'

export default function Pager({ page, totalPages, busy, onChange }) {
  const { t, i18n } = useTranslation('complaints')
  const language = i18n.resolvedLanguage
  if (totalPages < 2) return null

  function button(target, label, previous) {
    const disabled = busy || target < 1 || target > totalPages
    return (
      <button
        type="button"
        className={cx(styles.outline, styles.pageButton)}
        aria-disabled={disabled || undefined}
        onClick={() => {
          if (!disabled) onChange(target)
        }}
      >
        {previous && <Icon name="chevron_right" size={20} className={styles.back} />}
        <span>{label}</span>
        {!previous && <Icon name="chevron_right" size={20} />}
      </button>
    )
  }

  return (
    <nav className={styles.pager} aria-label={t('pager.label')}>
      <p className={styles.pageOf}>
        {t('pager.position', {
          page: formatNumber(page, language),
          total: formatNumber(totalPages, language),
        })}
      </p>
      {button(page - 1, t('pager.previous'), true)}
      {button(page + 1, t('pager.next'), false)}
    </nav>
  )
}
