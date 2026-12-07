import { useTranslation } from 'react-i18next'
import MapView from '../../common/map/MapView'

export default function LocationMap({ latitude, longitude, address }) {
  const { t } = useTranslation('complaints')
  const point = { latitude, longitude }

  return (
    <>
      <p className="sr-only">
        {t('detail.pinText', { address, latitude: latitude.toFixed(5), longitude: longitude.toFixed(5) })}
      </p>
      <MapView view={{ ...point, zoom: 17 }} pin={point} label={t('detail.pinMap')} touchDragging={false} />
    </>
  )
}
