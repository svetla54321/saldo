import { useEffect, useState } from 'react'
import { userMessage } from '../../api/client'
import { previewDay, resetDay, saveDay } from '../../api/endpoints'
import type { CostResponse, DayEntry, DayResponse, Direction, Person } from '../../api/types'
import { Drawer } from '../../shared/Drawer'
import { capitalize, decimal, eur, formatDay, parseDecimal, signed } from '../../shared/format'
import { LockIcon } from '../../shared/icons'
import { ABSENCE, DIRECTION } from '../../shared/labels'
import { useToast } from '../../shared/toastContext'

type Who = 'COLLEAGUE' | 'ME' | 'NONE'

interface Draft {
  who: Who
  direction: Direction
  km: string
  tollPayer: '' | Person
  fuelAmount: string
  tollAmount: string
  note: string
}

const WHO_OPTIONS: { value: Who; title: string; hint: string; pip: string; letter: string }[] = [
  { value: 'COLLEAGUE', title: 'Vozi kolega', hint: 'Octavia, gorivo i ENC plaća kolega', pip: 'k-col', letter: 'K' },
  { value: 'ME', title: 'Vozim ja', hint: 'Audi, gorivo i ENC plaćam ja', pip: 'k-me', letter: 'J' },
  { value: 'NONE', title: 'Nismo išli zajedno', hint: 'Bez troška', pip: 'k-skip', letter: '–' },
]

function initialDraft(day: DayResponse): Draft {
  const entry = day.entry
  const who: Who = entry
    ? entry.status === 'SKIPPED' ? 'NONE' : (entry.driver ?? 'COLLEAGUE')
    : day.driver ?? (day.scheduled && day.kind !== 'HOLIDAY' && day.kind !== 'ABSENCE' ? 'COLLEAGUE' : 'NONE')
  return {
    who,
    direction: entry?.direction ?? day.direction ?? 'BOTH',
    km: entry?.km != null ? decimal(entry.km, 1) : '',
    tollPayer: entry?.tollPayer ?? '',
    fuelAmount: entry?.fuelAmount != null ? decimal(entry.fuelAmount, 2) : '',
    tollAmount: entry?.tollAmount != null ? decimal(entry.tollAmount, 2) : '',
    note: entry?.note ?? '',
  }
}

function toEntry(draft: Draft): DayEntry | null {
  const note = draft.note.trim() || null
  if (draft.who === 'NONE') {
    return { status: 'SKIPPED', driver: null, direction: null, km: null, tollPayer: null, fuelAmount: null, tollAmount: null, note }
  }
  const km = parseDecimal(draft.km)
  const fuelAmount = parseDecimal(draft.fuelAmount)
  const tollAmount = parseDecimal(draft.tollAmount)
  if ((draft.km && km === null) || (draft.fuelAmount && fuelAmount === null) || (draft.tollAmount && tollAmount === null)) {
    return null
  }
  return {
    status: 'DRIVEN',
    driver: draft.who,
    direction: draft.direction,
    km,
    tollPayer: draft.tollPayer || null,
    fuelAmount,
    tollAmount,
    note,
  }
}

function defaultDescription(day: DayResponse) {
  if (day.absenceType) return `odsutnost (${ABSENCE[day.absenceType].toLowerCase()})`
  if (day.holidayName) return 'blagdan, bez vožnje'
  if (day.scheduled) return 'po rasporedu vozi kolega'
  return 'izvan rasporeda, bez vožnje'
}

interface DayDrawerProps {
  day: DayResponse
  onClose: () => void
  onSaved: () => void
}

export function DayDrawer({ day, onClose, onSaved }: DayDrawerProps) {
  const [draft, setDraft] = useState(() => initialDraft(day))
  const [cost, setCost] = useState<CostResponse | null>(day.cost)
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)
  const toast = useToast()
  const entry = toEntry(draft)
  const entryKey = JSON.stringify(entry)

  useEffect(() => {
    const requested: DayEntry | null = JSON.parse(entryKey)
    if (day.locked || !requested || requested.status === 'SKIPPED') return
    const controller = new AbortController()
    const timer = window.setTimeout(() => {
      previewDay(day.day, requested, controller.signal)
        .then((preview) => {
          setCost(preview.cost)
          setError(null)
        })
        .catch((reason) => {
          if (!controller.signal.aborted) setError(userMessage(reason))
        })
    }, 250)
    return () => {
      controller.abort()
      window.clearTimeout(timer)
    }
  }, [day.day, day.locked, entryKey])

  const update = (patch: Partial<Draft>) => setDraft((current) => ({ ...current, ...patch }))

  async function handleSave() {
    if (!entry) {
      setError('Provjeri brojeve, decimale piši sa zarezom ili točkom.')
      return
    }
    setBusy(true)
    try {
      await saveDay(day.day, entry)
      toast('Dan spremljen')
      onSaved()
      onClose()
    } catch (reason) {
      setError(userMessage(reason))
    } finally {
      setBusy(false)
    }
  }

  async function handleReset() {
    setBusy(true)
    try {
      await resetDay(day.day)
      toast('Dan vraćen na raspored')
      onSaved()
      onClose()
    } catch (reason) {
      setError(userMessage(reason))
    } finally {
      setBusy(false)
    }
  }

  const subtitle = (
    <>
      Zadano: {defaultDescription(day)}
      {day.future && ' · budući dan, ulazi u projekciju'}
    </>
  )

  return (
    <Drawer title={capitalize(formatDay(day.day))} subtitle={subtitle} onClose={onClose}>
      {day.holidayName && (
        <div className="note" style={{ background: 'var(--red-soft)' }}>
          <span className="small">{day.holidayName}. Ako ste ipak išli, odaberi vožnju i ona će se računati.</span>
        </div>
      )}

      {day.locked ? (
        <>
          <div className="note info">
            <span className="small">
              <LockIcon /> Dan je zaključan poravnanjem. Za izmjenu poništi zadnje poravnanje.
            </span>
          </div>
          {day.cost ? <CostTable cost={day.cost} /> : <p className="muted">Ovaj dan nema troška.</p>}
        </>
      ) : (
        <>
          <div className="opts" role="radiogroup" aria-label="Tko je vozio">
            {WHO_OPTIONS.map((option) => (
              <button
                key={option.value}
                className="opt"
                role="radio"
                aria-checked={draft.who === option.value}
                aria-pressed={draft.who === option.value}
                onClick={() => update({ who: option.value })}
              >
                <span className={`pip ${option.pip}`}>{option.letter}</span>
                <span>
                  <span className="t">{option.title}</span>
                  <br />
                  <span className="s">{option.hint}</span>
                </span>
              </button>
            ))}
          </div>

          {draft.who !== 'NONE' && (
            <>
              <div className="seg" role="group" aria-label="Smjer">
                {(Object.keys(DIRECTION) as Direction[]).map((direction) => (
                  <button key={direction} aria-pressed={draft.direction === direction} onClick={() => update({ direction })}>
                    {DIRECTION[direction]}
                  </button>
                ))}
              </div>
              <label className="field">
                Kilometri
                <input
                  id="day-km"
                  inputMode="decimal"
                  value={draft.km}
                  placeholder={cost ? `${decimal(cost.km, 1)} (zadano)` : 'zadano'}
                  onChange={(event) => update({ km: event.target.value })}
                />
                <span className="hint">Ostavi prazno za udaljenost relacije.</span>
              </label>
              <details className="more">
                <summary>Plaćanje i ručni iznosi</summary>
                <div className="stack-v">
                  <label className="field">
                    ENC platio
                    <select
                      id="day-toll-payer"
                      value={draft.tollPayer}
                      onChange={(event) => update({ tollPayer: event.target.value as Draft['tollPayer'] })}
                    >
                      <option value="">Vozač</option>
                      <option value="ME">Ja</option>
                      <option value="COLLEAGUE">Kolega</option>
                    </select>
                  </label>
                  <div className="fields">
                    <label className="field">
                      Gorivo, €
                      <input id="day-fuel" inputMode="decimal" value={draft.fuelAmount} placeholder="izračun"
                        onChange={(event) => update({ fuelAmount: event.target.value })} />
                    </label>
                    <label className="field">
                      ENC, €
                      <input id="day-toll" inputMode="decimal" value={draft.tollAmount} placeholder="izračun"
                        onChange={(event) => update({ tollAmount: event.target.value })} />
                    </label>
                  </div>
                </div>
              </details>
            </>
          )}

          <label className="field">
            Napomena
            <textarea id="day-note" value={draft.note} onChange={(event) => update({ note: event.target.value })} />
          </label>

          {draft.who !== 'NONE' && cost ? <CostTable cost={cost} /> : draft.who === 'NONE' && <p className="muted">Ovaj dan nema troška.</p>}
          {error && <p className="form-error" role="alert">{error}</p>}

          <div className="row" style={{ marginTop: 'auto' }}>
            <button className="btn primary" onClick={handleSave} disabled={busy}>
              Spremi
            </button>
            {day.entry && (
              <button className="btn" onClick={handleReset} disabled={busy}>
                Vrati na raspored
              </button>
            )}
          </div>
        </>
      )}
    </Drawer>
  )
}

function CostTable({ cost }: { cost: CostResponse }) {
  return (
    <table className="calc" aria-label="Izračun">
      <tbody>
        <tr>
          <td>Udaljenost</td>
          <td>{decimal(cost.km, 1)} km</td>
        </tr>
        <tr>
          <td>Gorivo, {decimal(cost.liters, 3)} L × {decimal(cost.fuelPrice, 2)} €</td>
          <td>{eur(cost.fuel)}</td>
        </tr>
        <tr>
          <td>ENC, {cost.passes} × {eur(cost.tollPerPass)}</td>
          <td>{eur(cost.toll)}</td>
        </tr>
        <tr>
          <td>Ukupno</td>
          <td>{eur(cost.total)}</td>
        </tr>
        <tr>
          <td>Tvoj udio</td>
          <td>{eur(cost.myShare)}</td>
        </tr>
        <tr>
          <td>Platio si</td>
          <td>{eur(cost.paidByMe)}</td>
        </tr>
        <tr className="total">
          <td>Tvoj neto</td>
          <td>{signed(cost.myNet)}</td>
        </tr>
      </tbody>
    </table>
  )
}
