import { useId } from 'react'
import { useTranslation } from 'react-i18next'
import { Link, useParams } from 'react-router-dom'
import { currentUser } from '../../api/client'
import { cx } from '../../common/cx'
import { formatDate } from '../../common/format'
import Icon from '../../common/icons/Icon'
import PageBand from '../../common/layout/PageBand'
import ComplaintProgress from '../home/ComplaintProgress'
import StaffPanel from '../staff/StaffPanel'
import { officialName } from '../staff/staffRules'
import StatusBadge from '../ui/StatusBadge'
import { useComplaint } from '../useComplaintsData'
import ComplaintHistory from './ComplaintHistory'
import ComplaintPhotos from './ComplaintPhotos'
import LocationMap from './LocationMap'
import styles from './ComplaintDetail.module.css'

function hasPin(complaint) {
  return complaint.latitude != null && complaint.longitude != null
}

function isClosed(status) {
  return status === 'RESOLVED' || status === 'REJECTED'
}

function Problem({ problem, backLabel, onRetry }) {
  const { t } = useTranslation('complaints')
  const notFound = problem === 'notFound'
  return (
    <div className={cx(styles.card, styles.message)} role="alert">
      <span className={styles.messageIcon}>
        <Icon name="error" />
      </span>
      <p className={styles.messageText}>{t(notFound ? 'detail.notFound.body' : 'detail.error')}</p>
      {notFound ? (
        <Link to="/complaints" className={styles.outline}>
          {backLabel}
        </Link>
      ) : (
        <button type="button" className={styles.outline} onClick={onRetry}>
          {t('detail.retry')}
        </button>
      )}
    </div>
  )
}

function StatusSection({ complaint, className }) {
  const { t } = useTranslation('complaints')
  const titleId = useId()
  return (
    <section className={cx(styles.card, className, 'rise')} style={{ '--delay': 2 }} aria-labelledby={titleId}>
      <div className={styles.cardHead}>
        <h2 id={titleId} className={styles.cardTitle}>
          {t('detail.status')}
        </h2>
        <StatusBadge status={complaint.status} />
      </div>
      <div className={styles.track}>
        <ComplaintProgress complaint={complaint} />
      </div>
    </section>
  )
}

function ResponseSection({ response, className }) {
  const { t, i18n } = useTranslation('complaints')
  const titleId = useId()
  return (
    <section
      className={cx(styles.card, styles.response, className, 'rise')}
      style={{ '--delay': 3 }}
      aria-labelledby={titleId}
    >
      <div className={styles.responseHead}>
        <span className={styles.responseIcon}>
          <Icon name="campaign" size={22} />
        </span>
        <h2 id={titleId} className={styles.cardTitle}>
          {t('detail.response')}
        </h2>
      </div>
      <p className={styles.responseText}>{response.text}</p>
      <p className={styles.responseMeta}>
        <time dateTime={response.respondedAt}>
          {t('detail.respondedAt', { date: formatDate(response.respondedAt, i18n.resolvedLanguage) })}
        </time>
      </p>
    </section>
  )
}

function HistorySection({ complaint, className }) {
  const { t } = useTranslation('complaints')
  const titleId = useId()
  return (
    <section className={cx(styles.card, className, 'rise')} style={{ '--delay': 4 }} aria-labelledby={titleId}>
      <h2 id={titleId} className={styles.cardTitle}>
        {t('detail.history')}
      </h2>
      <ComplaintHistory complaint={complaint} />
    </section>
  )
}

function DetailsSection({ complaint, categoryName, className }) {
  const { t } = useTranslation('complaints')
  const titleId = useId()
  const residentName = complaint.staff?.residentName
  const assigned = complaint.assignedOfficial

  return (
    <section className={cx(styles.card, className, 'rise')} style={{ '--delay': 4 }} aria-labelledby={titleId}>
      <h2 id={titleId} className={styles.cardTitle}>
        {t('detail.details')}
      </h2>
      <dl className={styles.facts}>
        <div className={styles.fact}>
          <dt>{t('detail.description')}</dt>
          <dd className={styles.description}>{complaint.description}</dd>
        </div>
        {categoryName && (
          <div className={styles.fact}>
            <dt>{t('detail.category')}</dt>
            <dd lang="sq">{categoryName}</dd>
          </div>
        )}
        <div className={styles.fact}>
          <dt>{t('detail.address')}</dt>
          <dd>{complaint.address}</dd>
        </div>
        {hasPin(complaint) && (
          <div className={styles.fact}>
            <dt>{t('detail.pin')}</dt>
            <dd className={styles.pin}>
              <LocationMap
                latitude={complaint.latitude}
                longitude={complaint.longitude}
                address={complaint.address}
              />
            </dd>
          </div>
        )}
        <ComplaintPhotos complaintId={complaint.id} canAdd={!complaint.staff && !isClosed(complaint.status)} />
        {residentName && (
          <div className={styles.fact}>
            <dt>{t('detail.submittedBy')}</dt>
            <dd>{residentName}</dd>
          </div>
        )}
        {assigned && (
          <div className={styles.fact}>
            <dt>{t('detail.assignedTo')}</dt>
            <dd>{officialName(assigned, t)}</dd>
          </div>
        )}
      </dl>
      {!complaint.staff && <p className={styles.privacy}>{t('detail.privacy')}</p>}
    </section>
  )
}

function ComplaintBody({ complaint, categoryName, onSaved }) {
  const response = complaint.officialResponse

  if (complaint.staff) {
    return (
      <div className={styles.staffBody}>
        <div className={styles.mainColumn}>
          <StatusSection complaint={complaint} />
          {response && <ResponseSection response={response} />}
          <DetailsSection complaint={complaint} categoryName={categoryName} />
        </div>
        <StaffPanel complaint={complaint} onSaved={onSaved} className={cx(styles.actions, 'rise')} />
        <HistorySection complaint={complaint} className={styles.staffHistory} />
      </div>
    )
  }

  return (
    <div className={cx(styles.body, response && styles.withResponse)}>
      <StatusSection complaint={complaint} className={styles.status} />
      {response && <ResponseSection response={response} className={styles.responseArea} />}
      <HistorySection complaint={complaint} className={styles.history} />
      <DetailsSection complaint={complaint} categoryName={categoryName} className={styles.details} />
    </div>
  )
}

export default function ComplaintDetailPage() {
  const { id } = useParams()
  const { t, i18n } = useTranslation('complaints')
  const language = i18n.resolvedLanguage
  const { status, complaint, categoryNames, problem, retry, refresh } = useComplaint(id)
  const staffView = currentUser()?.role === 'OFFICIAL' || Boolean(complaint?.staff)
  const backLabel = t(staffView ? 'detail.backQueue' : 'detail.back')
  const ready = status === 'ready'
  const notFound = status === 'error' && problem === 'notFound'
  let heading = t('detail.heading')
  if (ready) heading = complaint.title
  if (notFound) heading = t('detail.notFound.title')

  return (
    <>
      <title>{t('common:pageTitle', { page: heading })}</title>
      <PageBand>
        <div className="wrap">
          <Link to="/complaints" className={styles.back}>
            <Icon name="chevron_right" size={20} className={styles.backIcon} />
            <span>{backLabel}</span>
          </Link>
          <h1 className={cx(styles.title, 'rise')} tabIndex={-1}>
            {heading}
          </h1>
          {ready && (
            <p className={cx(styles.sub, 'rise')} style={{ '--delay': 1 }}>
              <span>{t('detail.number', { id: complaint.id })}</span>
              <span aria-hidden="true"> · </span>
              <span>{t('detail.sent', { date: formatDate(complaint.submittedAt, language) })}</span>
            </p>
          )}
        </div>
      </PageBand>
      <div className={cx('wrap', styles.content)}>
        {status === 'loading' && (
          <p role="status" className={styles.loading}>
            {t('detail.loading')}
          </p>
        )}
        {status === 'error' && <Problem problem={problem} backLabel={backLabel} onRetry={retry} />}
        {ready && (
          <ComplaintBody complaint={complaint} categoryName={categoryNames[complaint.categoryId]} onSaved={refresh} />
        )}
      </div>
    </>
  )
}
