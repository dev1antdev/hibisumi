import { type ComponentProps, useId } from 'react'
import styles from './TextField.module.css'

type Props = ComponentProps<'input'> & { label: string; hint?: string; error?: string }

export function TextField({ label, hint, error, ...rest }: Props) {
  const id = useId()
  const note = error ?? hint
  return (
    <div className={styles.field}>
      <label htmlFor={id}>{label}</label>
      <input {...rest} id={id} aria-invalid={error ? true : undefined} aria-describedby={note ? `${id}-note` : undefined} />
      {note && <p id={`${id}-note`} className={error ? styles.error : styles.hint}>{note}</p>}
    </div>
  )
}
