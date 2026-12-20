import { useCallback, useEffect, useRef } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { formatHelpDate, getHelpText, useHelpLanguage } from './helpText'
import { listHelpPosts } from './helpApi'
import { HELP_STATUSES, HELP_TYPES } from './helpOptions'
import { useHelpData } from './useHelpData'
import Icon from '../common/icons/Icon'
import PageBand from '../common/layout/PageBand'
import styles from './Help.module.css'

const PAGE_SIZE = 12
const MAX_PAGE = Math.floor(2147483647 / PAGE_SIZE)

function readPage(value) {
  const page = Number(value)
  return Number.isInteger(page) && page >= 0 && page <= MAX_PAGE ? page : 0
}

export default function HelpPostListPage() {
  const [params, setParams] = useSearchParams()
  const heading = useRef(null)
  const language = useHelpLanguage()
  const t = (key, values) => getHelpText(language, key, values)
  const number = new Intl.NumberFormat(language)
  const selectedType = params.get('type')
  const selectedStatus = params.get('status')
  const type = HELP_TYPES.includes(selectedType) ? selectedType : ''
  const status = HELP_STATUSES.includes(selectedStatus) ? selectedStatus : 'OPEN'
  const page = readPage(params.get('page'))
  const load = useCallback((signal) => listHelpPosts({ type, status, page, size: PAGE_SIZE }, signal), [type, status, page])
  const { data: posts, error, loading, reload } = useHelpData(load)
  const next = posts?.length === PAGE_SIZE && page < MAX_PAGE

  useEffect(() => {
    heading.current?.focus()
  }, [])

  function changeFilter(name, value) {
    const updated = new URLSearchParams(params)
    if (!value || value === 'OPEN') updated.delete(name)
    else updated.set(name, value)
    updated.delete('page')
    setParams(updated)
  }

  function goToPage(index) {
    const updated = new URLSearchParams(params)
    if (index > 0) updated.set('page', index)
    else updated.delete('page')
    setParams(updated)
  }

  return (
    <section className={styles.page} lang={language} aria-labelledby="help-heading">
      <title>{t('list.title')}</title>
      <PageBand>
        <div className={'wrap ' + styles.band}>
          <div className={styles.bandText}>
            <h1 ref={heading} id="help-heading" className={styles.title} tabIndex={-1}>{t('list.title')}</h1>
            <p className={styles.lead}><span className={styles.leadText}>{t('list.intro')}</span></p>
          </div>
          {error?.status !== 403 && (
            <Link className={styles.newPost} to={{ pathname: '/help/new', search: params.toString() }}>
              {t('actions.newPost')}
            </Link>
          )}
        </div>
      </PageBand>
      <div className={'wrap ' + styles.content}>
      <div className={styles.filters}>
        <div role="group" aria-labelledby="help-type-filter" className={styles.filterGroup}>
          <span id="help-type-filter" className={styles.filterLabel}>{t('fields.type')}</span>
          <div className={styles.chips}>
            {['', ...HELP_TYPES].map((option) => (
              <button key={option || 'ALL'} type="button" className={styles.chip} aria-pressed={type === option}
                onClick={() => changeFilter('type', option)}>
                {option ? t('types.' + option) : t('list.allTypes')}
              </button>
            ))}
          </div>
        </div>
        <div role="group" aria-labelledby="help-status-filter" className={styles.filterGroup}>
          <span id="help-status-filter" className={styles.filterLabel}>{t('fields.status')}</span>
          <div className={styles.chips}>
            {HELP_STATUSES.map((option) => (
              <button key={option} type="button" className={styles.chip} aria-pressed={status === option}
                onClick={() => changeFilter('status', option)}>
                {t('statuses.' + option)}
              </button>
            ))}
          </div>
        </div>
      </div>

      {loading && <p className={styles.feedback} role="status">{t('list.loading')}</p>}
      {error && (
        <div className={styles.problem}>
          <p role="alert">{t('errors.' + error.code) || t('errors.generic')}</p>
          {error.status !== 403 && <button className={styles.button} type="button" onClick={reload}>{t('actions.retry')}</button>}
        </div>
      )}
      {posts?.length === 0 && (
        <div className={styles.empty} role="status">
          <span className={styles.emptyIcon}><Icon name="wb_sunny" /></span>
          <p className={styles.emptyText}>{t(page ? 'list.emptyPage' : 'list.empty')}</p>
          {error?.status !== 403 && (
            <Link className={styles.outline} to={{ pathname: '/help/new', search: params.toString() }}>
              {t('actions.newPost')}
            </Link>
          )}
        </div>
      )}
      {posts?.length > 0 && (
        <ul className={styles.grid} aria-label={t('list.results')}>
          {posts.map((post) => (
            <li key={post.id} className={styles.post}>
              <div className={styles.tags}>
                <span className={styles.type}>{t('types.' + post.type)}</span>
                <span className={styles.badge}>{t('statuses.' + post.status)}</span>
              </div>
              <h2>
                <Link className={styles.postLink} to={{ pathname: '/help/' + post.id, search: params.toString() }}
                  aria-label={t('list.openNamed', { title: post.title })}>
                  {post.title}
                </Link>
              </h2>
              <div className={styles.metadata}>
                <time dateTime={post.publishedAt}>{formatHelpDate(post.publishedAt, language)}</time>
                <span>{t('list.responses', { count: post.responseCount, number: number.format(post.responseCount) })}</span>
              </div>
            </li>
          ))}
        </ul>
      )}
      {(page > 0 || next) && (
        <nav className={styles.pager} aria-label={t('pager.label')}>
          <button className={styles.button} type="button" onClick={() => goToPage(page - 1)} disabled={!page || loading}>{t('pager.previous')}</button>
          <span aria-current="page">{t('pager.page', { number: number.format(page + 1) })}</span>
          <button className={styles.button} type="button" onClick={() => goToPage(page + 1)} disabled={!next}>{t('pager.next')}</button>
        </nav>
      )}
      </div>
    </section>
  )
}
