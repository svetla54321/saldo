import { useState } from 'react'
import { Link } from 'react-router'
import { userMessage } from '../../api/client'
import { getCalendar, getOverview, resetDay, saveDay } from '../../api/endpoints'
import type { DayEntry, DayResponse, MonthResponse, OverviewResponse } from '../../api/types'
import { addDays, amount, capitalize, DOW_SHORT, dayOfWeek, eur, formatDate, formatDay, parseIso, signed, tripCount } from '../../shared/format'
import { LoadFailed, Loading } from '../../shared/LoadState'
import { dayLabel, kindClass, pipLetter } from '../../shared/labels'
import { useToast } from '../../shared/toastContext'
import { useLoad } from '../../shared/useLoad'
import { DayDrawer } from '../calendar/DayDrawer'
import { SettleDrawer } from '../settlements/SettleDrawer'
import { FuelCard } from './FuelCard'

const MONTH_SHORT = ['sij', 'velj', 'ožu', 'tra', 'svi', 'lip', 'srp', 'kol', 'ruj', 'lis', 'stu', 'pro']

const EMPTY_ENTRY: DayEntry = {
  status: 'SKIPPED',
  driver: null,
  direction: null,
  km: null,
  tollPayer: null,
  fuelAmount: null,
  tollAmount: null,
  note: null,
}

const QUICK: { key: 'COLLEAGUE' | 'ME' | 'NONE'; label: string; entry: DayEntry }[] = [
  { key: 'COLLEAGUE', label: 'Kolega vozi', entry: { ...EMPTY_ENTRY, status: 'DRIVEN', driver: 'COLLEAGUE', direction: 'BOTH' } },
  { key: 'ME', label: 'Vozim ja', entry: { ...EMPTY_ENTRY, status: 'DRIVEN', driver: 'ME', direction: 'BOTH' } },
  { key: 'NONE', label: 'Nismo išli', entry: EMPTY_ENTRY },
]

export function OverviewPage() {
  const { state, reload } = useLoad(async (signal) => {
    const overview = await getOverview(signal)
    const monday = addDays(overview.today, -((dayOfWeek(overview.today) + 6) % 7))
    const week = await getCalendar(monday, addDays(monday, 6), signal)
    return { overview, week }
  })
  const [open, setOpen] = useState<DayResponse | null>(null)
  const [settling, setSettling] = useState(false)

  if (state.status === 'loading') return <Loading />
  if (state.status === 'failed') return <LoadFailed error={state.error} onRetry={reload} />
  const { overview, week } = state.data

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Pregled</h1>
          <p>{capitalize(formatDay(overview.today))}</p>
        </div>
      </div>
      <div className="grid">
        <BalanceCard overview={overview} onSettle={() => setSettling(true)} onOpenToday={() => setOpen(overview.todayDay)} />
        <TodayCard overview={overview} onChanged={reload} />
        <WeekCard today={overview.today} week={week} onOpen={setOpen} />
        <MonthsCard months={overview.months} />
        <FuelCard state={overview.fuel} onChanged={reload} />
      </div>
      {open && <DayDrawer day={open} onClose={() => setOpen(null)} onSaved={reload} />}
      {settling && <SettleDrawer onClose={() => setSettling(false)} onSettled={reload} />}
    </>
  )
}

function BalanceCard({ overview, onSettle, onOpenToday }: { overview: OverviewResponse; onSettle: () => void; onOpenToday: () => void }) {
  const balance = overview.balance
  const who = balance > 0 ? 'Duguješ kolegi' : balance < 0 ? 'Kolega duguje tebi' : 'Poravnato'
  const trips = overview.colleagueTrips + overview.myTrips
  const last = overview.lastSettlement
  return (
    <section className="card hero span-7" aria-label="Otvoreni saldo">
      <div className="split">
        <span className="who">{who}</span>
        <span className="muted small">od {formatDate(overview.openFrom)}</span>
      </div>
      <div className={`amount ${balance < 0 ? 'neg' : 'pos'}`}>
        {amount(balance)}
        <small>€</small>
      </div>
      <div className="meta">
        <span className="num">{tripCount(trips)}</span>
        <span>{overview.colleagueTrips} kolega, {overview.myTrips} ja</span>
        <span>{last ? `zadnja uplata ${formatDate(last.paidOn)}` : 'još nema uplata'}</span>
      </div>
      <div className="row">
        <button className="btn primary" onClick={onSettle} disabled={balance === 0}>Poravnaj</button>
        <button className="btn" onClick={onOpenToday}>Uredi danas</button>
      </div>
    </section>
  )
}

function TodayCard({ overview, onChanged }: { overview: OverviewResponse; onChanged: () => void }) {
  const today = overview.todayDay
  const toast = useToast()
  const [busy, setBusy] = useState(false)
  const current = today.kind === 'I_DRIVE' ? 'ME' : today.kind === 'COLLEAGUE_DRIVES' ? 'COLLEAGUE' : 'NONE'

  async function choose(option: (typeof QUICK)[number]) {
    setBusy(true)
    try {
      const plainScheduledDay = today.scheduled && !today.holidayName && !today.absenceType
      if (option.key === 'COLLEAGUE' && plainScheduledDay) await resetDay(today.day)
      else await saveDay(today.day, option.entry)
      toast('Danas spremljeno')
      onChanged()
    } catch (reason) {
      toast(userMessage(reason))
    } finally {
      setBusy(false)
    }
  }

  return (
    <section className="card span-5">
      <h2>Danas, {DOW_SHORT[dayOfWeek(today.day)]} {formatDate(today.day)}</h2>
      {today.locked ? (
        <p className="muted">Dan je zaključan poravnanjem.</p>
      ) : (
        <div className="seg" role="group" aria-label="Što je bilo danas">
          {QUICK.map((option) => (
            <button key={option.key} aria-pressed={current === option.key} disabled={busy} onClick={() => choose(option)}>
              {option.label}
            </button>
          ))}
        </div>
      )}
      <div className="stats" style={{ marginTop: 18 }}>
        <div className="stat">
          <span className="v num">{today.cost ? signed(today.cost.myNet) : eur(0)}</span>
          <span className="l">tvoj neto za danas</span>
        </div>
        <div className="stat">
          <span className="v num">{signed(overview.projection.amount)}</span>
          <span className="l">do kraja mjeseca, još {tripCount(overview.projection.trips)}</span>
        </div>
      </div>
      <p className="muted small" style={{ marginTop: 14 }}>
        {today.holidayName && `Blagdan: ${today.holidayName}. `}
        Plus znači da ti duguješ, minus da tebi duguju.
      </p>
    </section>
  )
}

function WeekCard({ today, week, onOpen }: { today: string; week: DayResponse[]; onOpen: (day: DayResponse) => void }) {
  return (
    <section className="card span-12">
      <div className="split" style={{ marginBottom: 12 }}>
        <h2 style={{ margin: 0 }}>Ovaj tjedan</h2>
        <Link className="btn ghost small" to="/kalendar">Kalendar</Link>
      </div>
      <div className="week">
        {week.map((day) => (
          <button key={day.day} className={`wd ${kindClass(day)}${day.day === today ? ' today' : ''}`}
            onClick={() => onOpen(day)} aria-label={`${formatDay(day.day)}: ${dayLabel(day) || 'bez vožnje'}`}>
            <span className="d">{DOW_SHORT[dayOfWeek(day.day)]}</span>
            <span className="n">{parseIso(day.day).getUTCDate()}</span>
            <span className="pip">{pipLetter(day)}</span>
            <span className="d num">{day.cost ? signed(day.cost.myNet) : ' '}</span>
          </button>
        ))}
      </div>
    </section>
  )
}

function MonthsCard({ months }: { months: MonthResponse[] }) {
  const max = Math.max(1, ...months.map((month) => Math.abs(month.total)))
  return (
    <section className="card span-8">
      <h2>Tvoj udio po mjesecima</h2>
      <div className="bars" role="img" aria-label="Obračunati i projicirani udio po mjesecima">
        {months.map((month) => {
          return (
            <div className="bar" key={`${month.year}-${month.month}`}>
              <span className="val num">{eur(month.total)}</span>
              <div className="stack" style={{ height: Math.max(4, (Math.abs(month.total) / max) * 140) }}>
                {month.done !== 0 && <div className="done" style={{ flex: Math.abs(month.done) }} />}
                {month.projected !== 0 && <div className="proj" style={{ flex: Math.abs(month.projected) }} />}
              </div>
              <span className="lbl">{MONTH_SHORT[month.month - 1]}</span>
            </div>
          )
        })}
      </div>
      <div className="legend" style={{ marginTop: 12 }}>
        <span><i className="sw" style={{ background: 'var(--sign)' }} />obračunato</span>
        <span>
          <i className="sw" style={{ background: 'repeating-linear-gradient(135deg,var(--accent-soft) 0 3px,transparent 3px 6px)', border: '1px solid var(--sign)' }} />
          projekcija po rasporedu
        </span>
        <span>od studenog do ožujka vrijedi sezonski ENC</span>
      </div>
    </section>
  )
}
