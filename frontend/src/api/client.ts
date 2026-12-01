const API_BASE = '/api/v1'
const SAFE_METHODS = new Set(['GET', 'HEAD', 'OPTIONS'])

let onSignedOut = () => {}

export function setSignedOutHandler(handler: () => void) {
  onSignedOut = handler
}

function csrfToken() {
  return document.cookie
    .split('; ')
    .find((cookie) => cookie.startsWith('XSRF-TOKEN='))
    ?.slice('XSRF-TOKEN='.length)
}

interface FieldViolation {
  field: string
  code: string
  message: string
}

interface ProblemDetail {
  detail?: string
  title?: string
  code?: string
  requestId?: string
  errors?: FieldViolation[]
}

export class ApiError extends Error {
  readonly status: number
  readonly code: string | undefined
  readonly requestId: string | null
  readonly errors: FieldViolation[]

  constructor(status: number, requestId: string | null, problem?: ProblemDetail) {
    super(problem?.detail ?? problem?.title ?? `HTTP ${status}`)
    this.name = 'ApiError'
    this.status = status
    this.code = typeof problem?.code === 'string' ? problem.code : undefined
    this.requestId = typeof problem?.requestId === 'string' ? problem.requestId : requestId
    this.errors = Array.isArray(problem?.errors) ? problem.errors : []
  }
}

export async function apiFetch<T>(path: string, init?: RequestInit): Promise<T> {
  const headers = new Headers(init?.headers)
  const token = csrfToken()
  if (token && !SAFE_METHODS.has(init?.method ?? 'GET')) headers.set('X-XSRF-TOKEN', token)

  let response: Response
  try {
    response = await fetch(`${API_BASE}${path}`, { ...init, headers })
  } catch (error) {
    if (init?.signal?.aborted) throw error
    throw new ApiError(0, null)
  }

  if (!response.ok) {
    if (response.status === 401) onSignedOut()
    const isProblem = response.headers.get('Content-Type')?.includes('application/problem+json')
    const problem = isProblem ? await response.json().catch(() => undefined) : undefined
    throw new ApiError(response.status, response.headers.get('X-Request-Id'), problem)
  }

  if (response.status === 204) return undefined as T
  return (await response.json()) as T
}

export function sendJson<T>(path: string, method: 'POST' | 'PUT', body: unknown) {
  return apiFetch<T>(path, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  })
}

const MESSAGES = new Map<string, string>([
  ['KM_OUT_OF_RANGE', 'Kilometri moraju biti između 0,1 i 500.'],
  ['CONSUMPTION_OUT_OF_RANGE', 'Potrošnja mora biti između 1 i 30 L/100 km.'],
  ['FUEL_PRICE_OUT_OF_RANGE', 'Cijena mora biti između 0,80 i 4,00 €/L.'],
  ['AMOUNT_OUT_OF_RANGE', 'Iznos nije u dopuštenom rasponu.'],
  ['MY_SHARE_OUT_OF_RANGE', 'Udio mora biti između 0 i 1.'],
  ['OPENING_BALANCE_OUT_OF_RANGE', 'Početni saldo je prevelik.'],
  ['DATE_RANGE_REVERSED', 'Datum "do" ne smije biti prije datuma "od".'],
  ['DATE_RANGE_TOO_LONG', 'Razdoblje je predugo.'],
  ['DRIVER_REQUIRED', 'Odaberi tko je vozio.'],
  ['DIRECTION_REQUIRED', 'Odaberi smjer.'],
  ['NOTE_TOO_LONG', 'Napomena može imati najviše 500 znakova.'],
  ['DAY_LOCKED', 'Dan je zaključan poravnanjem. Za izmjenu poništi zadnje poravnanje.'],
  ['DAY_BEFORE_TRACKING_START', 'Dan je prije početka praćenja.'],
  ['SCHEDULE_RULE_CONFLICT', 'Novi raspored mora početi nakon trenutnog.'],
  ['CUTOFF_OUT_OF_RANGE', 'Datum presjeka mora biti između prvog otvorenog dana i danas.'],
  ['NOTHING_TO_SETTLE', 'Nema ničega za poravnati.'],
  ['SETTLEMENT_NOT_FOUND', 'Nema poravnanja za poništiti.'],
  ['OPENING_STATE_LOCKED', 'Početak praćenja i početni saldo ne mogu se mijenjati nakon prvog poravnanja.'],
  ['LAST_FUEL_PRICE', 'Ne možeš obrisati jedinu važeću cijenu.'],
  ['FUEL_PRICE_NOT_PROPOSED', 'Ta cijena više nije prijedlog.'],
  ['LOGIN_FAILED', 'Pogrešno korisničko ime ili lozinka.'],
  ['REQUEST_FORBIDDEN', 'Zahtjev je odbijen. Osvježi stranicu i pokušaj ponovno.'],
  ['CONCURRENT_CHANGE', 'Podaci su se upravo promijenili. Osvježi i pokušaj ponovno.'],
])

export function userMessage(error: unknown): string {
  if (error instanceof ApiError) {
    if (error.status === 0) return 'Poslužitelj nije dostupan. Je li aplikacija pokrenuta?'
    if (error.status >= 500) {
      const reference = error.requestId ? ` Oznaka: ${error.requestId}` : ''
      return `Nešto je pošlo krivo na poslužitelju.${reference}`
    }
    const code = error.errors[0]?.code ?? error.code
    return (code && MESSAGES.get(code)) || error.message
  }
  return 'Neočekivana greška.'
}
