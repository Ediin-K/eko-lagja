import Icon from '../../common/icons/Icon'
import styles from '../Notices.module.css'

export default function DoneMessage({ children }) {
  return (
    <div role="status">
      {children && (
        <p className={styles.done}>
          <Icon name="check" size={20} />
          <span>{children}</span>
        </p>
      )}
    </div>
  )
}
