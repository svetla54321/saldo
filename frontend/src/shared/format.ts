export const MONTHS = ['siječanj', 'veljača', 'ožujak', 'travanj', 'svibanj', 'lipanj', 'srpanj', 'kolovoz', 'rujan', 'listopad', 'studeni', 'prosinac']
const MONTHS_GENITIVE = ['siječnja', 'veljače', 'ožujka', 'travnja', 'svibnja', 'lipnja', 'srpnja', 'kolovoza', 'rujna', 'listopada', 'studenoga', 'prosinca']
export const DOW_SHORT = ['ned', 'pon', 'uto', 'sri', 'čet', 'pet', 'sub']
const DOW_LONG = ['nedjelja', 'ponedjeljak', 'utorak', 'srijeda', 'četvrtak', 'petak', 'subota']

const money = new Intl.NumberFormat('hr-HR', { minimumFractionDigits: 2, maximumFractionDigits: 2 })

export function round2(value: number) {
  return Math.sign(value) * Math.round(Math.abs(value) * 100 + 1e-9) / 100
}

export function eur(value: number) {
  return `${money.format(round2(value))} €`
}

export function amount(value: number) {
  return money.format(Math.abs(round2(value)))
}

export function signedAmount(value: number) {
  const rounded = round2(value)
  const sign = rounded > 0 ? '+' : rounded < 0 ? '−' : ''
  return `${sign}${money.format(Math.abs(rounded))}`
}

export function signed(value: number) {
  return `${signedAmount(value)} €`
}

export function decimal(value: number, digits: number) {
  return new Intl.NumberFormat('hr-HR', { minimumFractionDigits: digits, maximumFractionDigits: digits }).format(value)
}

export function parseDecimal(text: string): number | null {
  const normalized = text.replace(/\s/g, '').replace(',', '.')
  if (normalized === '') return null
  const value = Number(normalized)
  return Number.isFinite(value) ? value : null
}

export function parseIso(iso: string) {
  const [year, month, day] = iso.split('-').map(Number)
  return new Date(Date.UTC(year, month - 1, day))
}

export function toIso(date: Date) {
  return date.toISOString().slice(0, 10)
}

export function addDays(iso: string, days: number) {
  const date = parseIso(iso)
  date.setUTCDate(date.getUTCDate() + days)
  return toIso(date)
}

export function dayOfWeek(iso: string) {
  return parseIso(iso).getUTCDay()
}

export function endOfMonth(iso: string) {
  const date = parseIso(iso)
  return toIso(new Date(Date.UTC(date.getUTCFullYear(), date.getUTCMonth() + 1, 0)))
}

export function formatDate(iso: string) {
  const date = parseIso(iso)
  return `${date.getUTCDate()}. ${date.getUTCMonth() + 1}. ${date.getUTCFullYear()}.`
}

export function formatDay(iso: string) {
  const date = parseIso(iso)
  return `${DOW_LONG[date.getUTCDay()]}, ${date.getUTCDate()}. ${MONTHS_GENITIVE[date.getUTCMonth()]}`
}

export function formatDateTime(instant: string) {
  return new Intl.DateTimeFormat('hr-HR', { dateStyle: 'short', timeStyle: 'short', timeZone: 'Europe/Zagreb' })
    .format(new Date(instant))
}

export function capitalize(text: string) {
  return text.charAt(0).toUpperCase() + text.slice(1)
}

export function monthTitle(year: number, month: number) {
  return `${capitalize(MONTHS[month - 1])} ${year}.`
}

export function tripCount(count: number) {
  const lastTwo = count % 100
  const last = count % 10
  if (last === 1 && lastTwo !== 11) return `${count} vožnja`
  if (last >= 2 && last <= 4 && (lastTwo < 12 || lastTwo > 14)) return `${count} vožnje`
  return `${count} vožnji`
}
