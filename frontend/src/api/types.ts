export type Person = 'ME' | 'COLLEAGUE'
export type DayKind = 'COLLEAGUE_DRIVES' | 'I_DRIVE' | 'SKIPPED' | 'ABSENCE' | 'HOLIDAY' | 'NO_TRIP' | 'BEFORE_START'
export type DayStatus = 'DRIVEN' | 'SKIPPED'
export type Direction = 'BOTH' | 'TO_WORK' | 'FROM_WORK'
export type AbsenceType = 'VACATION' | 'SICK_LEAVE' | 'REMOTE' | 'OTHER'
export type FuelType = 'DIESEL' | 'PETROL'
export type TollProfile = 'STANDARD' | 'PREPAID'
export type FuelPriceSource = 'MANUAL' | 'MINISTRY'
export type FuelPriceStatus = 'ACTIVE' | 'PROPOSED' | 'REJECTED'
export type Weekday = 'MONDAY' | 'TUESDAY' | 'WEDNESDAY' | 'THURSDAY' | 'FRIDAY' | 'SATURDAY' | 'SUNDAY'

export interface CostResponse {
  km: number
  liters: number
  fuelPrice: number
  fuel: number
  tollPerPass: number
  passes: number
  toll: number
  total: number
  myShare: number
  paidByMe: number
  myNet: number
}

export interface DayEntry {
  status: DayStatus
  driver: Person | null
  direction: Direction | null
  km: number | null
  tollPayer: Person | null
  fuelAmount: number | null
  tollAmount: number | null
  note: string | null
}

export interface DayResponse {
  day: string
  kind: DayKind
  scheduled: boolean
  holidayName: string | null
  absenceType: AbsenceType | null
  absentPerson: Person | null
  driver: Person | null
  direction: Direction | null
  entry: DayEntry | null
  locked: boolean
  future: boolean
  conflict: boolean
  cost: CostResponse | null
}

export interface FuelPriceResponse {
  id: number
  fuelType: FuelType
  validFrom: string
  price: number
  source: FuelPriceSource
  status: FuelPriceStatus
  fetchedAt: string | null
}

export interface FuelPriceState {
  current: FuelPriceResponse
  proposal: FuelPriceResponse | null
  lastCheckAt: string | null
  lastCheckFailed: boolean
}

export interface SettlementResponse {
  id: number
  cutoffDate: string
  amountDue: number
  amountPaid: number
  paidOn: string
  payer: Person
  carryOver: number
  note: string | null
  tripCount: number
}

export interface SettlementPreview {
  openFrom: string
  cutoffDate: string
  carryIn: number
  amountDue: number
  payer: Person
  trips: DayResponse[]
}

export interface MonthResponse {
  year: number
  month: number
  done: number
  projected: number
  total: number
  trips: number
}

export interface OverviewResponse {
  today: string
  balance: number
  openFrom: string
  colleagueTrips: number
  myTrips: number
  lastSettlement: SettlementResponse | null
  todayDay: DayResponse
  projection: { amount: number; trips: number; until: string }
  months: MonthResponse[]
  fuel: FuelPriceState
}

export interface AbsenceResponse {
  id: number
  person: Person
  type: AbsenceType
  startDate: string
  endDate: string
  note: string | null
}

export interface VehicleResponse {
  id: number
  owner: Person
  name: string
  fuelType: FuelType
  tollProfile: TollProfile
  consumptions: { validFrom: string; litersPer100km: number }[]
}

export interface RouteDistanceResponse {
  validFrom: string
  roundTripKm: number
}

export interface TollTariffResponse {
  profile: TollProfile
  validFrom: string
  baseOneWay: number
  discount: number
  seasonalDiscount: number | null
  perPassToday: number
}

export interface ScheduleRuleResponse {
  id: number
  validFrom: string
  validTo: string | null
  weekdays: Weekday[]
  driver: Person
}

export interface SettingsResponse {
  trackingStart: string
  openingBalance: number
  myShare: number
  fuelAutoApply: boolean
  lastFuelCheckAt: string | null
  lastFuelCheckFailed: boolean
  openingStateEditable: boolean
}

export interface UserResponse {
  username: string
}
