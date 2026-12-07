import { useEffect, useId, useRef } from 'react'
import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import { cx } from '../common/cx'
import Icon from '../common/icons/Icon'
import card from '../common/ui/FeedCard.module.css'
import styles from './MapQuestion.module.css'

export default function MapQuestion({ map, onClosed }) {
  const { t } = useTranslation('home')
  const titleId = useId()
  const { question } = map
  const closed = question === 'shown' || question === 'declined'
  const open = question !== null && !closed
  const wasOpenRef = useRef(open)

  useEffect(() => {
    if (wasOpenRef.current && closed) onClosed()
    wasOpenRef.current = open
  }, [open, closed, onClosed])

  return (
    <>
      <p role="status" className="sr-only">
        {question === 'shown' && t('map.shown')}
        {question === 'declined' && t('map.later')}
      </p>
      {open && (
        <section className={cx(card.card, styles.question, 'rise')} style={{ '--delay': 2 }} aria-labelledby={titleId}>
          <div className={styles.head}>
            <span className={styles.icon}>
              <Icon name="location_on" filled />
            </span>
            <h2 id={titleId} className={styles.title}>
              {t('map.question')}
            </h2>
          </div>
          <p className={styles.text}>{t('map.explanation')}</p>
          <div role="alert">
            {question === 'failed' && <p className={styles.problem}>{t(`map.errors.${map.problem}`)}</p>}
          </div>
          <div className={styles.actions}>
            {question === 'failed' ? (
              <>
                <Link to="/settings" className={cx(card.button, card.outline)}>
                  {t('map.openSettings')}
                </Link>
                <button type="button" className={cx(card.button, styles.quiet)} onClick={map.dismiss}>
                  {t('map.close')}
                </button>
              </>
            ) : (
              <>
                <button
                  type="button"
                  className={cx(card.button, styles.yes)}
                  onClick={question === 'asking' ? map.accept : undefined}
                  aria-disabled={question === 'locating' || undefined}
                >
                  {t(question === 'locating' ? 'map.locating' : 'map.yes')}
                </button>
                <button type="button" className={cx(card.button, card.outline)} onClick={map.decline}>
                  {t('map.notNow')}
                </button>
              </>
            )}
          </div>
        </section>
      )}
    </>
  )
}
