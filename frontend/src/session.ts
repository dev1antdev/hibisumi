import { queryOptions } from '@tanstack/react-query'
import { api } from './api'

export type Session = {
  account: { id: string; name: string; administrator: boolean } | null
  /** True while the server has no accounts. */
  firstAccount: boolean
}

export const sessionQuery = queryOptions({
  queryKey: ['session'],
  queryFn: () => api<Session>('GET', '/api/session'),
  retry: false,
  refetchInterval: (query) => (query.state.status === 'error' ? 5000 : false),
})
