import { useEffect, useState, type FormEvent } from 'react'
import { userMessage } from '../../api/client'
import { previewSettlement, settle } from '../../api/endpoints'
import type { SettlementPreview } from '../../api/types'
import { Drawer } from '../../shared/Drawer'
import { amount, decimal, eur, formatDate, parseDecimal, round2, signed, tripCount } from '../../shared/format'
import { useToast } from '../../shared/toastContext'

const todayIso = () => new Date().toLocaleDateString('sv-SE')

export function SettleDrawer({ onClose, onSettled }: { onClose: () => void; onSettled: () => void }) {
  const [cutoff, setCutoff] = useState(todayIso)
  const [preview, setPreview] = useState<SettlementPreview | null>(null)
  const [paid, setPaid] = useState('')
  const [paidOn, setPaidOn] = useState(todayIso)
  const [note, setNote] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)
  const toast = useToast()

  useEffect(() => {
    const controller = new AbortController()
    previewSettlement(cutoff, controller.signal)
      .then((result) => {
        setPreview(result)
        setPaid(decimal(Math.abs(result.amountDue), 2))
        setError(null)
      })
      .catch((reason) => {
        if (controller.signal.aborted) return
        setPreview(null)
        setError(userMessage(reason))
      })
    return () => controller.abort()
  }, [cutoff])

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    const amountPaid = parseDecimal(paid)
    if (amountPaid === null || amountPaid <= 0) {
      setError('Upiši uplaćeni iznos veći od nule.')
      return
    }
    setBusy(true)
    try {
      const result = await settle({ cutoffDate: cutoff, amountPaid, paidOn, note: note.trim() || null })
      toast(result.carryOver === 0 ? 'Poravnano, saldo je nula' : `Poravnano, ostatak ${signed(result.carryOver)} prelazi dalje`)
      onSettled()
      onClose()
    } catch (reason) {
      setError(userMessage(reason))
    } finally {
      setBusy(false)
    }
  }

  const due = preview?.amountDue ?? 0
  const paidValue = parseDecimal(paid) ?? 0
  const rest = preview ? round2(preview.payer === 'ME' ? due - paidValue : due + paidValue) : 0

  return (
    <Drawer title="Poravnaj" subtitle={`Zaključava sve dane do ${formatDate(cutoff)}`} onClose={onClose}>
      <div className="stat">
        <span className="l">{preview?.payer === 'COLLEAGUE' ? 'Kolega plaća tebi' : 'Plaćaš kolegi'}</span>
        <span className="v num" style={{ fontSize: 40 }}>{amount(due)} €</span>
        {preview && (
          <span className="muted small">
            {tripCount(preview.trips.length)} od {formatDate(preview.openFrom)}
            {preview.carryIn !== 0 && `, prijenos ${signed(preview.carryIn)}`}
          </span>
        )}
      </div>
      <form id="settle-form" className="fields" style={{ gridTemplateColumns: '1fr 1fr' }} onSubmit={handleSubmit}>
        <label className="field">
          Zaključno s danom
          <input type="date" id="settle-cutoff" value={cutoff} max={todayIso()} required onChange={(event) => setCutoff(event.target.value)} />
        </label>
        <label className="field">
          Datum uplate
          <input type="date" id="settle-paid-on" value={paidOn} required onChange={(event) => setPaidOn(event.target.value)} />
        </label>
        <label className="field">
          Uplaćeno, €
          <input id="settle-paid" inputMode="decimal" value={paid} required onChange={(event) => setPaid(event.target.value)} />
        </label>
        <div className="field">
          Ostatak
          <span className="num" style={{ padding: '9px 0' }}>{rest === 0 ? eur(0) : signed(rest)}</span>
        </div>
        <label className="field" style={{ gridColumn: '1 / -1' }}>
          Napomena
          <textarea id="settle-note" value={note} onChange={(event) => setNote(event.target.value)} />
        </label>
        {error && <p className="form-error" role="alert" style={{ gridColumn: '1 / -1' }}>{error}</p>}
        <button className="btn primary" type="submit" disabled={busy || !preview} style={{ gridColumn: '1 / -1' }}>
          Potvrdi uplatu
        </button>
      </form>
    </Drawer>
  )
}
