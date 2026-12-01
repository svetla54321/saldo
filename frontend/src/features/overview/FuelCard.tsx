import { useState } from 'react'
import { userMessage } from '../../api/client'
import { acceptFuelPrice, checkFuelPrice, rejectFuelPrice } from '../../api/endpoints'
import type { FuelPriceState } from '../../api/types'
import { decimal, formatDate, formatDateTime } from '../../shared/format'
import { useToast } from '../../shared/toastContext'

const SOURCE = { MANUAL: 'ručni unos', MINISTRY: 'Ministarstvo gospodarstva' }

export function FuelCard({ state, onChanged }: { state: FuelPriceState; onChanged: () => void }) {
  const toast = useToast()
  const [busy, setBusy] = useState(false)
  const { current, proposal } = state

  async function run(action: () => Promise<unknown>, message: string) {
    setBusy(true)
    try {
      await action()
      toast(message)
      onChanged()
    } catch (reason) {
      toast(userMessage(reason))
    } finally {
      setBusy(false)
    }
  }

  const change = proposal ? ((proposal.price - current.price) / current.price) * 100 : 0

  return (
    <section className="card span-4 price">
      <h2 style={{ margin: 0 }}>Eurodizel</h2>
      <div className="big num">
        {decimal(current.price, 2)}
        <small>€/L</small>
      </div>
      <div className="muted small">
        vrijedi od {formatDate(current.validFrom)} · {SOURCE[current.source]}
      </div>
      {proposal ? (
        <div className="note">
          <div>
            Nova cijena na pumpama u Ivanić-Gradu: <b className="num">{decimal(proposal.price, 2)} €/L</b>{' '}
            <span className="num">({change > 0 ? '+' : ''}{decimal(change, 1)} %)</span>
          </div>
          <div className="muted small">
            Podatak s tražilice Ministarstva gospodarstva. Ako ga primijeniš, vožnje od {formatDate(proposal.validFrom)} računaju se po
            toj cijeni.
          </div>
          <div className="row">
            <button className="btn primary" disabled={busy} onClick={() => run(() => acceptFuelPrice(proposal.id), 'Nova cijena primijenjena')}>
              Primijeni
            </button>
            <button className="btn" disabled={busy} onClick={() => run(() => rejectFuelPrice(proposal.id), 'Prijedlog odbačen')}>
              Odbaci
            </button>
          </div>
        </div>
      ) : (
        <div className="note info">
          <span className="small">
            {state.lastCheckAt
              ? state.lastCheckFailed
                ? `Zadnja provjera ${formatDateTime(state.lastCheckAt)} nije uspjela.`
                : `Nema novih prijedloga. Zadnja provjera ${formatDateTime(state.lastCheckAt)}.`
              : 'Cijena se provjerava svako jutro u 7:30.'}
          </span>
          <div>
            <button className="btn small" disabled={busy} onClick={() => run(checkFuelPrice, 'Provjera gotova')}>
              Provjeri sada
            </button>
          </div>
        </div>
      )}
    </section>
  )
}
