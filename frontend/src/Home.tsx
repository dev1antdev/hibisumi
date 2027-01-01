import { useQuery } from '@tanstack/react-query'
import styles from './Page.module.css'

/** Placeholder until the week screen (PLN.03). Shows that the page, the server and the database work together. */
export function Home() {
  const health = useQuery({
    queryKey: ['health'],
    queryFn: async () => {
      const response = await fetch('/actuator/health')
      if (!response.ok) throw new Error(`Health check returned ${response.status}`)
      return true
    },
    retry: false,
    refetchInterval: 5000,
  })

  return (
    <main className={styles.page}>
      <h1>Planner</h1>
      <p role="status">
        {health.isPending
          ? 'Checking the server…'
          : health.isError
            ? 'The server or its database is not answering. This page checks again every 5 seconds.'
            : 'The server and its database are running.'}
      </p>
    </main>
  )
}
