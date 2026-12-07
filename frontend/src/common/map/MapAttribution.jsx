import { Trans, useTranslation } from 'react-i18next'
import { cx } from '../cx'
import styles from './MapView.module.css'

export default function MapAttribution({ className }) {
  const { t } = useTranslation('common')

  return (
    <p className={cx(styles.attribution, className)}>
      <Trans
        t={t}
        i18nKey="map.attribution"
        components={{
          osm: <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noopener" />,
        }}
      />
    </p>
  )
}
