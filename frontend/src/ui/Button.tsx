import type { ComponentProps } from 'react'
import styles from './Button.module.css'

type Props = ComponentProps<'button'> & {
  primary?: boolean
  /** Work is in progress. The button keeps the focus and ignores clicks. */
  busy?: boolean
}

export function Button({ primary, busy, onClick, type = 'button', ...rest }: Props) {
  return (
    <button
      {...rest}
      type={type}
      className={primary ? `${styles.button} ${styles.primary}` : styles.button}
      aria-disabled={busy || undefined}
      onClick={(event) => (busy ? event.preventDefault() : onClick?.(event))}
    />
  )
}
