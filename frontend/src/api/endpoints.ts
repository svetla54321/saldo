import { apiFetch, sendJson } from './client'
import type {
  AbsenceResponse,
  AbsenceType,
  DayEntry,
  DayResponse,
  FuelPriceResponse,
  FuelPriceState,
  OverviewResponse,
  Person,
  RouteDistanceResponse,
  ScheduleRuleResponse,
  SettingsResponse,
  SettlementPreview,
  SettlementResponse,
  TollTariffResponse,
  UserResponse,
  VehicleResponse,
  Weekday,
} from './types'

export const getCurrentUser = (signal?: AbortSignal) => apiFetch<UserResponse>('/auth/me', { signal })

export const login = (username: string, password: string) =>
  apiFetch<void>('/auth/login', { method: 'POST', body: new URLSearchParams({ username, password }) })

export const logout = () => apiFetch<void>('/auth/logout', { method: 'POST' })

export const getOverview = (signal?: AbortSignal) => apiFetch<OverviewResponse>('/overview', { signal })

export const getCalendar = (from: string, to: string, signal?: AbortSignal) =>
  apiFetch<DayResponse[]>(`/calendar?from=${from}&to=${to}`, { signal })

export const saveDay = (day: string, entry: DayEntry) => sendJson<DayResponse>(`/days/${day}`, 'PUT', entry)

export const previewDay = (day: string, entry: DayEntry, signal?: AbortSignal) =>
  apiFetch<DayResponse>(`/days/${day}/preview`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(entry),
    signal,
  })

export const resetDay = (day: string) => apiFetch<DayResponse>(`/days/${day}`, { method: 'DELETE' })

export const getAbsences = (signal?: AbortSignal) => apiFetch<AbsenceResponse[]>('/absences', { signal })

export const createAbsence = (absence: {
  person: Person
  type: AbsenceType
  startDate: string
  endDate: string
  note: string | null
}) => sendJson<AbsenceResponse>('/absences', 'POST', absence)

export const deleteAbsence = (id: number) => apiFetch<void>(`/absences/${id}`, { method: 'DELETE' })

export const getFuelPrices = (signal?: AbortSignal) => apiFetch<FuelPriceResponse[]>('/fuel-prices', { signal })

export const getFuelPriceState = (signal?: AbortSignal) => apiFetch<FuelPriceState>('/fuel-prices/state', { signal })

export const addFuelPrice = (validFrom: string, price: number) =>
  sendJson<FuelPriceResponse>('/fuel-prices', 'POST', { fuelType: 'DIESEL', validFrom, price })

export const checkFuelPrice = () => apiFetch<FuelPriceState>('/fuel-prices/check', { method: 'POST' })

export const acceptFuelPrice = (id: number) => apiFetch<FuelPriceResponse>(`/fuel-prices/${id}/accept`, { method: 'POST' })

export const rejectFuelPrice = (id: number) => apiFetch<FuelPriceResponse>(`/fuel-prices/${id}/reject`, { method: 'POST' })

export const deleteFuelPrice = (id: number) => apiFetch<void>(`/fuel-prices/${id}`, { method: 'DELETE' })

export const getVehicles = (signal?: AbortSignal) => apiFetch<VehicleResponse[]>('/vehicles', { signal })

export const addConsumption = (vehicleId: number, validFrom: string, litersPer100km: number) =>
  sendJson<VehicleResponse>(`/vehicles/${vehicleId}/consumptions`, 'POST', { validFrom, litersPer100km })

export const getRouteDistances = (signal?: AbortSignal) =>
  apiFetch<RouteDistanceResponse[]>('/route-distances', { signal })

export const addRouteDistance = (validFrom: string, roundTripKm: number) =>
  sendJson<RouteDistanceResponse>('/route-distances', 'POST', { validFrom, roundTripKm })

export const getTollTariffs = (signal?: AbortSignal) => apiFetch<TollTariffResponse[]>('/toll-tariffs', { signal })

export const getScheduleRules = (signal?: AbortSignal) =>
  apiFetch<ScheduleRuleResponse[]>('/schedule-rules', { signal })

export const addScheduleRule = (validFrom: string, weekdays: Weekday[], driver: Person) =>
  sendJson<ScheduleRuleResponse>('/schedule-rules', 'POST', { validFrom, weekdays, driver })

export const getSettlements = (signal?: AbortSignal) => apiFetch<SettlementResponse[]>('/settlements', { signal })

export const previewSettlement = (cutoff: string, signal?: AbortSignal) =>
  apiFetch<SettlementPreview>(`/settlements/preview?cutoff=${cutoff}`, { signal })

export const settle = (request: { cutoffDate: string; amountPaid: number; paidOn: string; note: string | null }) =>
  sendJson<SettlementResponse>('/settlements', 'POST', request)

export const undoLatestSettlement = () => apiFetch<void>('/settlements/latest', { method: 'DELETE' })

export const getSettings = (signal?: AbortSignal) => apiFetch<SettingsResponse>('/settings', { signal })

export const updateSettings = (settings: {
  trackingStart: string
  openingBalance: number
  myShare: number
  fuelAutoApply: boolean
}) => sendJson<SettingsResponse>('/settings', 'PUT', settings)
