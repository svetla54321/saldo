import type { AbsenceType, DayKind, DayResponse, Direction, Person, Weekday } from '../api/types'

export const PERSON: Record<Person, string> = { ME: 'Ja', COLLEAGUE: 'Kolega' }

export const ABSENCE: Record<AbsenceType, string> = {
  VACATION: 'Godišnji',
  SICK_LEAVE: 'Bolovanje',
  REMOTE: 'Rad od kuće',
  OTHER: 'Ostalo',
}

export const DIRECTION: Record<Direction, string> = {
  BOTH: 'Povratno',
  TO_WORK: 'Samo u Zagreb',
  FROM_WORK: 'Samo iz Zagreba',
}

export const WEEKDAYS: { value: Weekday; short: string }[] = [
  { value: 'MONDAY', short: 'pon' },
  { value: 'TUESDAY', short: 'uto' },
  { value: 'WEDNESDAY', short: 'sri' },
  { value: 'THURSDAY', short: 'čet' },
  { value: 'FRIDAY', short: 'pet' },
  { value: 'SATURDAY', short: 'sub' },
  { value: 'SUNDAY', short: 'ned' },
]

const KIND_CLASS: Record<DayKind, string> = {
  COLLEAGUE_DRIVES: 'col',
  I_DRIVE: 'me',
  SKIPPED: 'skip',
  ABSENCE: 'absence',
  HOLIDAY: 'holiday',
  NO_TRIP: 'none',
  BEFORE_START: 'before',
}

export function kindClass(day: DayResponse) {
  return `k-${KIND_CLASS[day.kind]}`
}

export function dayLabel(day: DayResponse) {
  switch (day.kind) {
    case 'COLLEAGUE_DRIVES':
      return day.direction && day.direction !== 'BOTH' ? DIRECTION[day.direction] : 'Vozi kolega'
    case 'I_DRIVE':
      return day.direction && day.direction !== 'BOTH' ? `Ja, ${DIRECTION[day.direction].toLowerCase()}` : 'Vozim ja'
    case 'SKIPPED':
      return 'Nismo išli'
    case 'ABSENCE':
      return day.absenceType ? ABSENCE[day.absenceType] : 'Odsutnost'
    case 'HOLIDAY':
      return day.holidayName ?? 'Blagdan'
    default:
      return ''
  }
}

export function pipLetter(day: DayResponse) {
  switch (day.kind) {
    case 'COLLEAGUE_DRIVES':
      return 'K'
    case 'I_DRIVE':
      return 'J'
    case 'SKIPPED':
      return '–'
    case 'HOLIDAY':
      return 'B'
    default:
      return ''
  }
}
