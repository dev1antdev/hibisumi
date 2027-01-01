/** A refused request. The status says what went wrong, `fields` holds the text for each wrong field. */
export class ApiError extends Error {
  constructor(
    readonly status: number,
    readonly fields: Record<string, string>,
    readonly retryAfter: number,
  ) {
    super(`The server answered with ${status}`)
  }
}

export async function api<T>(method: string, path: string, body?: object): Promise<T> {
  const headers: Record<string, string> = {}
  // The server compares this header with the cookie, so another site cannot send requests for the person.
  const token = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]+)/)?.[1]
  if (token) headers['X-XSRF-TOKEN'] = decodeURIComponent(token)
  const isForm = body instanceof URLSearchParams
  if (body && !isForm) headers['Content-Type'] = 'application/json'

  const response = await fetch(path, { method, headers, body: isForm ? body : body && JSON.stringify(body) })
  const text = await response.text()
  if (!response.ok) {
    const problem = response.headers.get('Content-Type')?.includes('json') ? JSON.parse(text) : {}
    throw new ApiError(response.status, problem.fields ?? {}, Number(response.headers.get('Retry-After')))
  }
  return (text ? JSON.parse(text) : undefined) as T
}
