import { useTranslation } from 'react-i18next'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { cx } from '../../common/cx'
import Icon from '../../common/icons/Icon'
import PageBand from '../../common/layout/PageBand'
import { editNotice, publishNotice } from '../noticesApi'
import styles from '../Notices.module.css'
import NoticesProblem from '../ui/NoticesProblem'
import { useIsOfficial, useNoticeForm } from '../useNoticesData'
import NoticeForm from './NoticeForm'
import { EMPTY_NOTICE, valuesOf } from './noticeRules'

function FormContent({ id }) {
  const { t } = useTranslation('notices')
  const navigate = useNavigate()
  const { status, notice, neighbourhoods, problem, retry } = useNoticeForm(id)

  async function submit(values) {
    if (id) {
      await editNotice(id, values)
      navigate(`/notices/${id}`, { state: { done: { action: 'edited' } } })
      return
    }
    const published = await publishNotice(values)
    navigate(`/notices/${published.id}`, { replace: true, state: { done: { action: 'published' } } })
  }

  if (status === 'loading') {
    return (
      <p role="status" className={styles.loading}>
        {t('form.loading')}
      </p>
    )
  }
  if (status === 'error') {
    return problem === 'notFound' ? (
      <NoticesProblem message={t('detail.notFound.body')}>
        <Link to="/notices" className={styles.outline}>
          {t('detail.back')}
        </Link>
      </NoticesProblem>
    ) : (
      <NoticesProblem message={t('form.loadError')} onRetry={retry} />
    )
  }
  return (
    <div className={cx(styles.card, styles.formCard, 'rise')} style={{ '--delay': 2 }}>
      <NoticeForm
        initial={notice ? valuesOf(notice) : EMPTY_NOTICE}
        neighbourhoods={neighbourhoods}
        urgentHint={t(id ? 'form.urgentHint' : 'form.urgentHintNew')}
        submitLabel={t(id ? 'form.save' : 'form.submit')}
        cancelTo={id ? `/notices/${id}` : '/notices'}
        onSubmit={submit}
      />
    </div>
  )
}

export default function NoticeFormPage() {
  const { id } = useParams()
  const { t } = useTranslation('notices')
  const official = useIsOfficial()
  const title = t(id ? 'form.editTitle' : 'form.newTitle')

  return (
    <div className="module-notices">
      <title>{t('common:pageTitle', { page: title })}</title>
      <PageBand>
        <div className="wrap">
          <Link to={id ? `/notices/${id}` : '/notices'} className={styles.back}>
            <Icon name="chevron_right" size={20} className={styles.backIcon} />
            <span>{t(id ? 'form.backToNotice' : 'detail.back')}</span>
          </Link>
          <h1 className={cx(styles.detailTitle, 'rise')} tabIndex={-1}>
            {title}
          </h1>
          {official && (
            <p className={cx(styles.lead, 'rise')} style={{ '--delay': 1 }}>
              <span className={styles.leadText}>{t(id ? 'form.editLead' : 'form.newLead')}</span>
            </p>
          )}
        </div>
      </PageBand>
      <div className={cx('wrap', styles.content)}>
        {official ? <FormContent key={id ?? 'new'} id={id} /> : <NoticesProblem message={t('form.notAllowed')} />}
      </div>
    </div>
  )
}
