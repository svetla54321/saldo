import { useState } from 'react'
import { ApiError, userMessage } from '../../api/client'
import { getSettlements, previewSettlement, undoLatestSettlement } from '../../api/endpoints'
import { eur, formatDate, signed, tripCount } from '../../shared/format'
import { LoadFailed, Loading } from '../../shared/LoadState'
import { dayLabel } from '../../shared/labels'
import { useToast } from '../../shared/toastContext'
import { useLoad } from '../../shared/useLoad'
import { SettleDrawer } from './SettleDrawer'

const todayIso = () => new Date().toLocaleDateString('sv-SE')

export function SettlementsPage() {
  const [version, setVersion] = useState(0)
  const [settling, setSettling] = useState(false)
  const toast = useToast()
  const open = useLoad(
    (signal) =>
      previewSettlement(todayIso(), signal).catch((error) => {
        if (error instanceof ApiError && error.code === 'CUTOFF_OUT_OF_RANGE') return null
        throw error
      }),
    String(version),
  )
  const history = useLoad((signal) => getSettlements(signal), String(version))
  const refresh = () => setVersion((current) => current + 1)

  async function handleUndo() {
    try {
      await undoLatestSettlement()
      toast('Poravnanje poništeno, dani su otključani')
      refresh()
    } catch (reason) {
      toast(userMessage(reason))
    }
  }

  const preview = open.state.status === 'ready' ? open.state.data : null
  const canSettle = !!preview && (preview.trips.length > 0 || preview.amountDue !== 0)

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Poravnanja</h1>
          <p>Uplata zaključa sve dane do datuma presjeka. Zaključani dani se više ne mijenjaju.</p>
        </div>
        <button className="btn primary" disabled={!canSettle} onClick={() => setSettling(true)}>
          Poravnaj {preview ? eur(Math.abs(preview.amountDue)) : ''}
        </button>
      </div>

      <section className="card">
        <h2>Otvoreno</h2>
        {open.state.status === 'loading' && <Loading />}
        {open.state.status === 'failed' && <LoadFailed error={open.state.error} onRetry={open.reload} />}
        {open.state.status === 'ready' && (!preview || !canSettle) && (
          <p className="muted">Nema otvorenih vožnji. Dani iz rasporeda pojavit će se ovdje kad prođu.</p>
        )}
        {preview && canSettle && (
          <div className="table-wrap">
            <table className="t">
              <thead>
                <tr>
                  <th>Datum</th>
                  <th>Vožnja</th>
                  <th className="n">Trošak</th>
                  <th className="n">Tvoj neto</th>
                </tr>
              </thead>
              <tbody>
                {preview.carryIn !== 0 && (
                  <tr>
                    <td>{formatDate(preview.openFrom)}</td>
                    <td className="muted">Prijenos iz prethodnog razdoblja</td>
                    <td className="n" />
                    <td className="n">{signed(preview.carryIn)}</td>
                  </tr>
                )}
                {preview.trips.map((day) => (
                  <tr key={day.day}>
                    <td>{formatDate(day.day)}</td>
                    <td>{dayLabel(day)}</td>
                    <td className="n">{day.cost ? eur(day.cost.total) : ''}</td>
                    <td className="n">{day.cost ? signed(day.cost.myNet) : ''}</td>
                  </tr>
                ))}
                <tr>
                  <td colSpan={3}><b>Ukupno</b></td>
                  <td className="n"><b>{signed(preview.amountDue)}</b></td>
                </tr>
              </tbody>
            </table>
          </div>
        )}
      </section>

      <section className="card">
        <h2>Povijest</h2>
        {history.state.status === 'loading' && <Loading />}
        {history.state.status === 'failed' && <LoadFailed error={history.state.error} onRetry={history.reload} />}
        {history.state.status === 'ready' && (
          <div className="list">
            {history.state.data.length === 0 && <p className="muted">Još nema poravnanja.</p>}
            {history.state.data.map((settlement, index) => (
              <div className="li" key={settlement.id}>
                <div>
                  <b>{settlement.payer === 'ME' ? 'Platio sam kolegi' : 'Kolega platio meni'} {eur(settlement.amountPaid)}</b>
                  <div className="muted small">
                    {formatDate(settlement.paidOn)} · zaključano do {formatDate(settlement.cutoffDate)} · {tripCount(settlement.tripCount)}
                    {settlement.carryOver !== 0 && ` · ostatak ${signed(settlement.carryOver)}`}
                  </div>
                </div>
                {index === 0 ? (
                  <button className="btn ghost" onClick={handleUndo}>Poništi</button>
                ) : (
                  <span className="chip ok">zaključano</span>
                )}
              </div>
            ))}
          </div>
        )}
      </section>
      {settling && <SettleDrawer onClose={() => setSettling(false)} onSettled={refresh} />}
    </>
  )
}
