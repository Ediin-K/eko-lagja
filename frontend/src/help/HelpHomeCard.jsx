import { Link, useSearchParams } from 'react-router-dom'
import { listHelpPosts } from './helpApi'
import { formatHelpDate, getHelpText, helpLanguage } from './helpText'
import { useHelpData } from './useHelpData'
import styles from './Help.module.css'

function loadLatestPost(signal) {
  return listHelpPosts({ status: 'OPEN', size: 1 }, signal)
}

export default function HelpHomeCard() {
  const [params] = useSearchParams()
  const language = helpLanguage(params)
  const t = (key, values) => getHelpText(language, key, values)
  const { data, error, loading, reload } = useHelpData(loadLatestPost)
  const post = data?.[0]
  const search = language === 'en' ? '?lang=en' : ''

  if (error?.status === 403) return null

  return (
    <section className={styles.page + ' ' + styles.homeCard} lang={language} aria-labelledby="help-home-heading">
      <article className={styles.post}>
        <h2 id="help-home-heading">{t('list.title')}</h2>
        {loading && <p role="status">{t('home.loading')}</p>}
        {error && (
          <div>
            <p role="alert">{t('errors.' + error.code) || t('errors.generic')}</p>
            <button type="button" className={styles.button} onClick={reload}>{t('actions.retry')}</button>
          </div>
        )}
        {data && !post && <p role="status">{t('home.empty')}</p>}
        {post && (
          <>
            <div className={styles.tags}>
              <span className={styles.type}>{t('types.' + post.type)}</span>
              <time className={styles.metadata} dateTime={post.publishedAt}>{formatHelpDate(post.publishedAt, language)}</time>
            </div>
            <h3>
              <Link className={styles.postLink} to={{ pathname: '/help/' + encodeURIComponent(post.id), search }}
                aria-label={t('list.openNamed', { title: post.title })}>
                {post.title}
              </Link>
            </h3>
          </>
        )}
        <Link className={styles.button + ' ' + styles.back} to={{ pathname: '/help', search }}>
          {t('home.all')}
        </Link>
      </article>
    </section>
  )
}
