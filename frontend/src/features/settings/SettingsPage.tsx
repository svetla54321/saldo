import { useState, type FormEvent } from 'react'
import { userMessage } from '../../api/client'
import { addScheduleRule, getScheduleRules, getSettings, logout, updateSettings } from '../../api/endpoints'
import type { Person, SettingsResponse, Weekday } from '../../api/types'
import { decimal, formatDate, parseDecimal } from '../../shared/format'
import { LoadFailed, Loading } from '../../shared/LoadState'
import { PERSON, WEEKDAYS } from '../../shared/labels'
import { useToast } from '../../shared/toastContext'
import { useLoad } from '../../shared/useLoad'

export function SettingsPage() {
  const { state, reload } = useLoad((signal) => getSettings(signal))
  return (
    <>
      <div className="page-head">
        <div>
          <h1>Postavke</h1>
          <p>Početak praćenja, raspored i automatska provjera cijena.</p>
        </div>
        <LogoutButton />
      </div>
      <div className="grid">
        <section className="card span-6">
          <h2>Općenito</h2>
          {state.status === 'loading' && <Loading />}
          {state.status === 'failed' && <LoadFailed error={state.error} onRetry={reload} />}
          {state.status === 'ready' && <SettingsForm settings={state.data} onSaved={reload} />}
        </section>
        <ScheduleCard />
      </div>
    </>
  )
}

function LogoutButton() {
  const toast = useToast()

  async function handleLogout() {
    try {
      await logout()
      window.location.assign('/')
    } catch (error) {
      toast(userMessage(error))
    }
  }

  return (
    <button className="btn" type="button" onClick={handleLogout}>
      Odjava
    </button>
  )
}

function SettingsForm({ settings, onSaved }: { settings: SettingsResponse; onSaved: () => void }) {
  const [trackingStart, setTrackingStart] = useState(settings.trackingStart)
  const [openingBalance, setOpeningBalance] = useState(decimal(settings.openingBalance, 2))
  const [myShare, setMyShare] = useState(decimal(settings.myShare * 100, 0))
  const [fuelAutoApply, setFuelAutoApply] = useState(settings.fuelAutoApply)
  const [error, setError] = useState<string | null>(null)
  const toast = useToast()

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    const balance = parseDecimal(openingBalance)
    const share = parseDecimal(myShare)
    if (balance === null || share === null) {
      setError('Provjeri brojeve.')
      return
    }
    try {
      await updateSettings({ trackingStart, openingBalance: balance, myShare: share / 100, fuelAutoApply })
      setError(null)
      toast('Postavke spremljene')
      onSaved()
    } catch (reason) {
      setError(userMessage(reason))
    }
  }

  const locked = !settings.openingStateEditable
  return (
    <form className="stack-v" onSubmit={handleSubmit}>
      <div className="fields">
        <label className="field">
          Početak praćenja
          <input type="date" id="tracking-start" value={trackingStart} disabled={locked} required
            onChange={(event) => setTrackingStart(event.target.value)} />
        </label>
        <label className="field">
          Početni saldo, €
          <input id="opening-balance" inputMode="decimal" value={openingBalance} disabled={locked}
            onChange={(event) => setOpeningBalance(event.target.value)} />
        </label>
        <label className="field">
          Moj udio, %
          <input id="my-share" inputMode="decimal" value={myShare} onChange={(event) => setMyShare(event.target.value)} />
        </label>
      </div>
      {locked && <p className="muted small">Početak i početni saldo zaključani su prvim poravnanjem.</p>}
      <label className="switch">
        <input type="checkbox" id="fuel-auto-apply" checked={fuelAutoApply} onChange={(event) => setFuelAutoApply(event.target.checked)} />
        Promjene cijene dizela do 10 % primijeni bez pitanja
      </label>
      <p className="muted small">
        Cijena se provjerava svako jutro u 7:30 na tražilici Ministarstva gospodarstva.
        {settings.lastFuelCheckAt && ` Zadnja provjera ${formatDate(settings.lastFuelCheckAt.slice(0, 10))}${settings.lastFuelCheckFailed ? ' nije uspjela' : ''}.`}
      </p>
      {error && <p className="form-error" role="alert">{error}</p>}
      <div>
        <button className="btn primary" type="submit">Spremi postavke</button>
      </div>
    </form>
  )
}

function ScheduleCard() {
  const { state, reload } = useLoad((signal) => getScheduleRules(signal))
  const [validFrom, setValidFrom] = useState(() => new Date().toLocaleDateString('sv-SE'))
  const [weekdays, setWeekdays] = useState<Weekday[]>(['MONDAY', 'TUESDAY', 'THURSDAY'])
  const [driver, setDriver] = useState<Person>('COLLEAGUE')
  const [error, setError] = useState<string | null>(null)
  const toast = useToast()

  function toggle(weekday: Weekday) {
    setWeekdays((current) => current.includes(weekday) ? current.filter((day) => day !== weekday) : [...current, weekday])
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    if (weekdays.length === 0) {
      setError('Odaberi barem jedan dan.')
      return
    }
    try {
      await addScheduleRule(validFrom, weekdays, driver)
      setError(null)
      toast('Raspored spremljen')
      reload()
    } catch (reason) {
      setError(userMessage(reason))
    }
  }

  const shortName = (weekday: Weekday) => WEEKDAYS.find((day) => day.value === weekday)?.short ?? weekday
  return (
    <section className="card span-6">
      <h2>Tjedni raspored</h2>
      {state.status === 'loading' && <Loading />}
      {state.status === 'failed' && <LoadFailed error={state.error} onRetry={reload} />}
      {state.status === 'ready' && (
        <div className="list">
          {[...state.data].reverse().map((rule) => (
            <div className="li" key={rule.id}>
              <div>
                <b>{rule.weekdays.map(shortName).join(', ')}</b> <span className="muted">· vozi {PERSON[rule.driver].toLowerCase()}</span>
                <div className="muted small">
                  od {formatDate(rule.validFrom)}{rule.validTo ? ` do ${formatDate(rule.validTo)}` : ', trenutno'}
                </div>
              </div>
              {!rule.validTo && <span className="chip ok">važeći</span>}
            </div>
          ))}
        </div>
      )}
      <form className="stack-v" style={{ marginTop: 14 }} onSubmit={handleSubmit}>
        <div className="chips" role="group" aria-label="Dani u tjednu">
          {WEEKDAYS.map((day) => (
            <button type="button" key={day.value} aria-pressed={weekdays.includes(day.value)} onClick={() => toggle(day.value)}>
              {day.short}
            </button>
          ))}
        </div>
        <div className="fields">
          <label className="field">
            Vrijedi od
            <input type="date" id="schedule-from" value={validFrom} required onChange={(event) => setValidFrom(event.target.value)} />
          </label>
          <label className="field">
            Obično vozi
            <select id="schedule-driver" value={driver} onChange={(event) => setDriver(event.target.value as Person)}>
              <option value="COLLEAGUE">Kolega</option>
              <option value="ME">Ja</option>
            </select>
          </label>
          <button className="btn primary" type="submit">Spremi raspored</button>
        </div>
      </form>
      {error && <p className="form-error" role="alert" style={{ marginTop: 10 }}>{error}</p>}
    </section>
  )
}
