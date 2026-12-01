import { useState } from 'react'
import { getCalendar } from '../../api/endpoints'
import type { DayResponse } from '../../api/types'
import { dayOfWeek, endOfMonth, formatDay, monthTitle, parseIso, signed, signedAmount, tripCount } from '../../shared/format'
import { LockIcon } from '../../shared/icons'
import { LoadFailed, Loading } from '../../shared/LoadState'
import { dayLabel, kindClass } from '../../shared/labels'
import { useLoad } from '../../shared/useLoad'
import { AbsencesCard } from './AbsencesCard'
import { DayDrawer } from './DayDrawer'

const HEADERS = ['pon', 'uto', 'sri', 'čet', 'pet', 'sub', 'ned']

function currentMonth() {
  const now = new Date()
  return { year: now.getFullYear(), month: now.getMonth() + 1 }
}

export function CalendarPage() {
  const [{ year, month }, setMonth] = useState(currentMonth)
  const [open, setOpen] = useState<DayResponse | null>(null)
  const first = `${year}-${String(month).padStart(2, '0')}-01`
  const last = endOfMonth(first)
  const { state, reload } = useLoad((signal) => getCalendar(first, last, signal), first)

  function shift(delta: number) {
    const date = new Date(Date.UTC(year, month - 1 + delta, 1))
    setMonth({ year: date.getUTCFullYear(), month: date.getUTCMonth() + 1 })
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Kalendar</h1>
          <p>Dani iz rasporeda računaju se sami. Klikni dan da upišeš odstupanje.</p>
        </div>
      </div>
      <section className="card">
        <div className="cal-head">
          <div className="row">
            <button className="btn" onClick={() => shift(-1)} aria-label="Prethodni mjesec">‹</button>
            <h2>{monthTitle(year, month)}</h2>
            <button className="btn" onClick={() => shift(1)} aria-label="Sljedeći mjesec">›</button>
          </div>
          {state.status === 'ready' && <MonthSummary days={state.data} />}
        </div>
        {state.status === 'loading' && <Loading />}
        {state.status === 'failed' && <LoadFailed error={state.error} onRetry={reload} />}
        {state.status === 'ready' && <MonthGrid days={state.data} onOpen={setOpen} />}
        <div className="legend" style={{ marginTop: 16 }}>
          <span><span className="pip k-col" style={{ width: 14, height: 14 }} />vozi kolega</span>
          <span><span className="pip k-me" style={{ width: 14, height: 14 }} />vozim ja</span>
          <span><span className="pip k-skip" style={{ width: 14, height: 14 }} />nismo išli</span>
          <span><span className="pip k-holiday" style={{ width: 14, height: 14 }} />blagdan</span>
          <span><span className="pip k-absence" style={{ width: 14, height: 14 }} />odsutnost</span>
          <span><i className="sw" style={{ border: '1.5px dashed var(--sign)' }} />budući dan</span>
        </div>
      </section>
      <AbsencesCard onChanged={reload} />
      {open && <DayDrawer day={open} onClose={() => setOpen(null)} onSaved={reload} />}
    </>
  )
}

function MonthSummary({ days }: { days: DayResponse[] }) {
  const trips = days.filter((day) => day.cost)
  const total = trips.reduce((sum, day) => sum + (day.cost?.myNet ?? 0), 0)
  return (
    <div className="muted">
      <span className="num">{tripCount(trips.length)}</span> · tvoj udio <b className="num">{signed(total)}</b>
    </div>
  )
}

function MonthGrid({ days, onOpen }: { days: DayResponse[]; onOpen: (day: DayResponse) => void }) {
  const lead = (dayOfWeek(days[0].day) + 6) % 7
  const [today] = useState(() => new Date().toLocaleDateString('sv-SE'))
  return (
    <div className="cal">
      {HEADERS.map((header) => <div className="dh" key={header}>{header}</div>)}
      {Array.from({ length: lead }, (_, index) => <div className="cell out" aria-hidden="true" key={`lead-${index}`} />)}
      {days.map((day) => {
        const weekend = [0, 6].includes(dayOfWeek(day.day))
        const label = dayLabel(day)
        const outside = day.entry && !day.scheduled && day.cost
        const classes = ['cell', kindClass(day), day.future && 'future', day.day === today && 'today', weekend && 'weekend']
          .filter(Boolean)
          .join(' ')
        return (
          <button key={day.day} className={classes} onClick={() => onOpen(day)}
            aria-label={`${formatDay(day.day)}: ${label || 'bez vožnje'}`}>
            <span className="dn">
              <span>{parseIso(day.day).getUTCDate()}</span>
              {day.locked ? <LockIcon /> : (day.conflict || outside) && <span className="dot" title="Izvan rasporeda" />}
            </span>
            <span className="tag">{label}</span>
            <span className="amt">{day.cost && <>{signedAmount(day.cost.myNet)}<span className="cur"> €</span></>}</span>
          </button>
        )
      })}
    </div>
  )
}
