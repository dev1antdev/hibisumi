import { useMutation, useQuery } from '@tanstack/react-query'
import { Outlet } from '@tanstack/react-router'
import { api } from './api'
import styles from './Page.module.css'
import { SignIn } from './SignIn'
import { sessionQuery } from './session'
import { Button } from './ui/Button'

/** Shows the page only to a signed-in person. The address stays, so signing in opens the page they asked for. */
export function App() {
  const { data: session, isError } = useQuery(sessionQuery)
  if (!session) {
    return (
      <main className={styles.page}>
        <h1>Planner</h1>
        <p role="status">
          {isError ? 'The server or its database is not answering. This page checks again every 5 seconds.' : 'Opening…'}
        </p>
      </main>
    )
  }
  return session.account ? <Outlet /> : <SignIn first={session.firstAccount} />
}

/** Placeholder until the week screen (PLN.03). */
export function Home() {
  const { data: session } = useQuery(sessionQuery)
  const signOut = useMutation({
    mutationFn: () => api('DELETE', '/api/session'),
    // A full load leaves nothing of this person in memory.
    onSuccess: () => location.assign('/'),
  })
  return (
    <main className={styles.page}>
      <h1>Planner</h1>
      <p>Signed in as {session?.account?.name}.</p>
      <Button busy={signOut.isPending} onClick={() => signOut.mutate()}>Sign out</Button>
      <p role="alert" className={styles.problem}>{signOut.isError && 'You are still signed in. Try again.'}</p>
    </main>
  )
}
