import { useEffect, useId, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { cx } from '../../common/cx'
import Icon from '../../common/icons/Icon'
import PageBand from '../../common/layout/PageBand'
import { createCategory, updateCategory } from '../complaintsApi'
import list from '../list/MyComplaints.module.css'
import { ListLoading } from '../list/MyComplaintsPage'
import staff from '../staff/Staff.module.css'
import { useCategoryAdmin } from '../useComplaintsData'
import CategoryForm from './CategoryForm'
import styles from './Categories.module.css'

function Problem({ problem, onRetry }) {
  const { t } = useTranslation('complaints')
  const notAllowed = problem === 'notAllowed'
  return (
    <div className={cx(list.card, list.message)} role="alert">
      <span className={cx(list.messageIcon, list.errorIcon)}>
        <Icon name="error" />
      </span>
      <p className={list.messageText}>{t(notAllowed ? 'categories.notAllowed' : 'categories.loadError')}</p>
      {!notAllowed && (
        <button type="button" className={list.outline} onClick={onRetry}>
          {t('categories.retry')}
        </button>
      )}
    </div>
  )
}

function CategoryItem({ category, departments, editing, onEdit, onClose, onSaved }) {
  const { t } = useTranslation('complaints')
  const headingId = useId()
  const buttonRef = useRef(null)
  const wasEditing = useRef(false)
  const department = departments.find((candidate) => candidate.id === category.departmentId)

  useEffect(() => {
    if (wasEditing.current && !editing) buttonRef.current?.focus()
    wasEditing.current = editing
  }, [editing])

  async function save(request) {
    await updateCategory(category.id, request)
    await onSaved(request.name)
  }

  return (
    <li className={styles.card}>
      <h3 id={headingId} className={styles.name} lang="sq">
        {category.name}
      </h3>
      {editing ? (
        <CategoryForm
          category={category}
          departments={departments}
          submitLabel={t('categories.save')}
          onSave={save}
          onSaved={onClose}
          onCancel={onClose}
        />
      ) : (
        <>
          <p className={styles.description} lang="sq">
            {category.description}
          </p>
          <dl className={styles.department}>
            <dt>{t('categories.handledBy')}</dt>
            <dd lang={department ? 'sq' : undefined}>
              {department?.name ?? t('categories.departmentNumber', { id: category.departmentId })}
            </dd>
          </dl>
          <button ref={buttonRef} type="button" className={list.outline} aria-describedby={headingId} onClick={onEdit}>
            {t('categories.edit')}
          </button>
        </>
      )}
    </li>
  )
}

function Categories({ categories, departments, refresh, reload }) {
  const { t } = useTranslation('complaints')
  const [editingId, setEditingId] = useState(null)
  const [savedName, setSavedName] = useState(null)
  const countId = useId()
  const addId = useId()
  const addRef = useRef(null)

  function edit(id) {
    setSavedName(null)
    setEditingId(id)
  }

  async function add(request) {
    setSavedName(null)
    await createCategory(request)
    await refresh().catch(reload)
  }

  async function changed(name) {
    await refresh().catch(reload)
    setSavedName(name)
  }

  return (
    <div className={styles.layout}>
      <section aria-labelledby={countId} className={styles.column}>
        <h2 id={countId} className={list.count}>
          {t('categories.count', { count: categories.length })}
        </h2>
        <p role="status" className={savedName ? staff.done : 'sr-only'}>
          {savedName && <Icon name="check" size={20} />}
          <span>{savedName ? t('categories.saved', { name: savedName }) : ''}</span>
        </p>
        <button type="button" className={cx(list.outline, styles.jump)} onClick={() => addRef.current?.querySelector('input').focus()}>
          {t('categories.addTitle')}
        </button>
        {categories.length === 0 && <p className={list.messageText}>{t('categories.empty')}</p>}
        <ul className={styles.list}>
          {categories.map((category) => (
            <CategoryItem
              key={category.id}
              category={category}
              departments={departments}
              editing={editingId === category.id}
              onEdit={() => edit(category.id)}
              onClose={() => setEditingId(null)}
              onSaved={changed}
            />
          ))}
        </ul>
      </section>
      <section ref={addRef} aria-labelledby={addId} className={cx(styles.card, styles.add)}>
        <h2 id={addId} className={styles.addTitle}>
          {t('categories.addTitle')}
        </h2>
        <CategoryForm
          departments={departments}
          submitLabel={t('categories.add')}
          secondary={editingId !== null}
          onSave={add}
        />
      </section>
    </div>
  )
}

export default function CategoriesPage() {
  const { t } = useTranslation('complaints')
  const { status, categories, departments, problem, retry, refresh } = useCategoryAdmin()
  const title = t('categories.title')

  return (
    <>
      <title>{t('common:pageTitle', { page: title })}</title>
      <PageBand>
        <div className="wrap">
          <h1 className={cx(list.title, 'rise')} tabIndex={-1}>
            {title}
          </h1>
          <p className={cx(list.lead, 'rise')} style={{ '--delay': 1 }}>
            <span className={list.leadText}>{t('categories.lead')}</span>
          </p>
        </div>
      </PageBand>
      <div className={cx('wrap', list.content)}>
        {status === 'loading' && <ListLoading label={t('categories.loading')} />}
        {status === 'error' && <Problem problem={problem} onRetry={retry} />}
        {status === 'ready' && <Categories categories={categories} departments={departments} refresh={refresh} reload={retry} />}
      </div>
    </>
  )
}
