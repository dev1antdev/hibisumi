import { useMutation, useQueryClient } from '@tanstack/react-query'
import { type FormEvent, useEffect, useRef } from 'react'
import { ApiError, api } from './api'
import styles from './Page.module.css'
import { sessionQuery } from './session'
import { Button } from './ui/Button'
import { TextField } from './ui/TextField'

/** @param first the server has no accounts yet, so this creates the administrator */
export function SignIn({ first }: { first: boolean }) {
  const form = useRef<HTMLFormElement>(null)
  const queries = useQueryClient()
  const signIn = useMutation({
    mutationFn: async ({ name, password }: { name: string; password: string }) => {
      if (first) await api('POST', '/api/accounts', { name, password })
      await api('POST', '/api/session', new URLSearchParams({ name, password }))
    },
    onSettled: () => queries.invalidateQueries(sessionQuery),
  })
  const problem = signIn.error
  const fields = problem instanceof ApiError ? problem.fields : {}

  useEffect(() => {
    form.current?.querySelector<HTMLInputElement>('[aria-invalid]')?.focus()
  }, [problem])

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const data = new FormData(event.currentTarget)
    if (!signIn.isPending) signIn.mutate({ name: String(data.get('name')), password: String(data.get('password')) })
  }

  return (
    <main className={styles.page}>
      <h1>{first ? 'Create the first account' : 'Sign in'}</h1>
      {first && <p>This account manages the server. Other people join later with an invitation from you.</p>}
      <form ref={form} className={styles.form} onSubmit={submit} noValidate>
        <TextField label="Name" name="name" autoComplete="username" autoCapitalize="none" spellCheck={false} error={fields.name} />
        <TextField
          label="Password"
          name="password"
          type="password"
          autoComplete={first ? 'new-password' : 'current-password'}
          hint={first ? 'At least 12 characters. A few random words work well.' : undefined}
          error={fields.password}
        />
        <div>
          <Button primary type="submit" busy={signIn.isPending}>{first ? 'Create account' : 'Sign in'}</Button>
        </div>
        <p role="alert" className={styles.problem}>{problem && !Object.keys(fields).length && explain(problem)}</p>
      </form>
    </main>
  )
}

function explain(problem: Error) {
  const status = problem instanceof ApiError ? problem.status : 0
  if (status === 401) return 'The name or the password is wrong.'
  if (status === 403) return 'You are not signed in. Reload the page and try again. If you are new here, ask for an invitation.'
  if (status === 429) return `Too many attempts. Try again in ${(problem as ApiError).retryAfter} seconds.`
  return 'The server is not answering. What you typed is still here, so try again in a moment.'
}
