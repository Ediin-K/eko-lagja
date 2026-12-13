import { useId } from 'react'
import { useTranslation } from 'react-i18next'
import { Link, useParams } from 'react-router-dom'
import { cx } from '../../common/cx'
import { formatDate } from '../../common/format'
import Icon from '../../common/icons/Icon'
import PageBand from '../../common/layout/PageBand'
import FileUpload from '../manage/FileUpload'
import ManageNotice from '../manage/ManageNotice'
import { noticeFileUrl } from '../noticesApi'
import { fileKind, fileSize, localDay, scopeOf } from '../noticeDisplay'
import styles from '../Notices.module.css'
import DoneMessage from '../ui/DoneMessage'
import NoticeTags from '../ui/NoticeTags'
import NoticesProblem from '../ui/NoticesProblem'
import { useDone } from '../useDone'
import { useIsOfficial, useNotice } from '../useNoticesData'

function DetailsSection({ notice, place }) {
  const { t, i18n } = useTranslation('notices')
  const titleId = useId()
  const scope = scopeOf(notice, place)

  return (
    <section className={cx(styles.card, 'rise')} style={{ '--delay': 3 }} aria-labelledby={titleId}>
      <h2 id={titleId} className={styles.cardTitle}>
        {t('detail.details')}
      </h2>
      <dl className={styles.facts}>
        <div className={styles.fact}>
          <dt>{t('detail.scope')}</dt>
          <dd>{t(`detail.scopeText.${scope.key}`, { name: scope.name, names: scope.names, count: scope.count })}</dd>
        </div>
        <div className={styles.fact}>
          <dt>{t('detail.validUntil')}</dt>
          <dd>
            <time dateTime={notice.expiresOn}>{formatDate(localDay(notice.expiresOn), i18n.resolvedLanguage)}</time>
          </dd>
        </div>
        {notice.category && (
          <div className={styles.fact}>
            <dt>{t('detail.category')}</dt>
            <dd lang="sq">{notice.category}</dd>
          </div>
        )}
      </dl>
    </section>
  )
}

function FilesSection({ files, children }) {
  const { t, i18n } = useTranslation('notices')
  const titleId = useId()

  return (
    <section className={cx(styles.card, 'rise')} style={{ '--delay': 4 }} aria-labelledby={titleId}>
      <h2 id={titleId} className={styles.cardTitle}>
        {t('detail.files')}
      </h2>
      {files.length === 0 && <p className={styles.noFiles}>{t('detail.noFiles')}</p>}
      {files.length > 0 && (
        <ul className={styles.files}>
          {files.map((file) => (
            <li key={file.id}>
              <a className={styles.file} href={noticeFileUrl(file.id)} target="_blank" rel="noopener noreferrer">
                <span className={styles.fileKind}>{fileKind(file.contentType)}</span>
                <span className={styles.fileText}>
                  <span className={styles.fileName}>{file.fileName}</span>
                  <span className={styles.fileSize}>
                    {fileSize(file.sizeBytes, i18n.resolvedLanguage, t)}
                    <span className="sr-only">, {t('detail.newTab')}</span>
                  </span>
                </span>
              </a>
            </li>
          ))}
        </ul>
      )}
      {children}
    </section>
  )
}

function NoticeBody({ notice, files, place, onUploaded }) {
  const official = useIsOfficial()
  return (
    <div className={styles.layout}>
      <article className={cx(styles.card, styles.body, 'rise')} style={{ '--delay': 2 }}>
        <p className={styles.fullText} lang="sq">
          {notice.content}
        </p>
      </article>
      <div className={styles.side}>
        {official && <ManageNotice notice={notice} />}
        <DetailsSection notice={notice} place={place} />
        {(official || files.length > 0) && (
          <FilesSection files={files}>
            {official && <FileUpload noticeId={notice.id} onUploaded={onUploaded} />}
          </FilesSection>
        )}
      </div>
    </div>
  )
}

export default function NoticeDetailPage() {
  const { id } = useParams()
  const { t, i18n } = useTranslation('notices')
  const { status, notice, files, place, problem, retry, refresh } = useNotice(id)
  const done = useDone()
  const ready = status === 'ready'
  const notFound = status === 'error' && problem === 'notFound'
  const heading = ready ? notice.title : notFound ? t('detail.notFound.title') : t('list.title')

  return (
    <div className="module-notices">
      <title>{t('common:pageTitle', { page: heading })}</title>
      <PageBand>
        <div className="wrap">
          <Link to="/notices" className={styles.back}>
            <Icon name="chevron_right" size={20} className={styles.backIcon} />
            <span>{t('detail.back')}</span>
          </Link>
          {ready && <NoticeTags notice={notice} className={cx(styles.bandTags, 'rise')} />}
          <h1 className={cx(styles.detailTitle, 'rise')} tabIndex={-1} lang={ready ? 'sq' : undefined}>
            {heading}
          </h1>
          {ready && (
            <p className={cx(styles.sub, 'rise')} style={{ '--delay': 1 }}>
              {t('common:byMunicipality', {
                when: t('detail.published', { date: formatDate(notice.publishedAt, i18n.resolvedLanguage) }),
              })}
            </p>
          )}
        </div>
      </PageBand>
      <div className={cx('wrap', styles.content)}>
        <DoneMessage>{ready && done && t(`detail.done.${done.action}`)}</DoneMessage>
        {status === 'loading' && (
          <p role="status" className={styles.loading}>
            {t('detail.loading')}
          </p>
        )}
        {notFound && (
          <NoticesProblem message={t('detail.notFound.body')}>
            <Link to="/notices" className={styles.outline}>
              {t('detail.back')}
            </Link>
          </NoticesProblem>
        )}
        {status === 'error' && !notFound && <NoticesProblem message={t('detail.error')} onRetry={retry} />}
        {ready && <NoticeBody key={notice.id} notice={notice} files={files} place={place} onUploaded={refresh} />}
      </div>
    </div>
  )
}
