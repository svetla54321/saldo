import { useState, type FormEvent } from 'react'
import { userMessage } from '../../api/client'
import {
  addConsumption,
  addFuelPrice,
  addRouteDistance,
  checkFuelPrice,
  deleteFuelPrice,
  getFuelPrices,
  getRouteDistances,
  getTollTariffs,
  getVehicles,
} from '../../api/endpoints'
import type { VehicleResponse } from '../../api/types'
import { decimal, eur, formatDate, parseDecimal } from '../../shared/format'
import { LoadFailed, Loading } from '../../shared/LoadState'
import { PERSON } from '../../shared/labels'
import { useToast } from '../../shared/toastContext'
import { useLoad } from '../../shared/useLoad'

const todayIso = () => new Date().toLocaleDateString('sv-SE')

export function PricesPage() {
  return (
    <>
      <div className="page-head">
        <div>
          <h1>Cijene</h1>
          <p>Svaka promjena vrijedi od svog datuma i ne dira zaključane dane.</p>
        </div>
      </div>
      <div className="grid">
        <FuelPricesCard />
        <RouteCard />
        <VehiclesCard />
        <TollCard />
      </div>
    </>
  )
}

function FuelPricesCard() {
  const { state, reload } = useLoad((signal) => getFuelPrices(signal))
  const [validFrom, setValidFrom] = useState(todayIso)
  const [price, setPrice] = useState('')
  const [error, setError] = useState<string | null>(null)
  const toast = useToast()

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    const value = parseDecimal(price)
    if (value === null) {
      setError('Upiši cijenu, npr. 1,79.')
      return
    }
    try {
      await addFuelPrice(validFrom, value)
      setPrice('')
      setError(null)
      toast('Cijena spremljena')
      reload()
    } catch (reason) {
      setError(userMessage(reason))
    }
  }

  async function run(action: () => Promise<unknown>, message: string) {
    try {
      await action()
      toast(message)
      reload()
    } catch (reason) {
      toast(userMessage(reason))
    }
  }

  return (
    <section className="card span-6">
      <div className="split" style={{ marginBottom: 14 }}>
        <h2 style={{ margin: 0 }}>Eurodizel</h2>
        <button className="btn small" onClick={() => run(checkFuelPrice, 'Provjera gotova')}>Provjeri Ministarstvo</button>
      </div>
      {state.status === 'loading' && <Loading />}
      {state.status === 'failed' && <LoadFailed error={state.error} onRetry={reload} />}
      {state.status === 'ready' && (
        <div className="timeline">
          {state.data.map((fuel, index) => (
            <div className={`tl${index === 0 ? ' first' : ''}`} key={fuel.id}>
              <span className="rail" />
              <div>
                <b className="num">{decimal(fuel.price, 2)} €/L</b>{' '}
                {fuel.status === 'PROPOSED' && <span className="chip">prijedlog</span>}
                <div className="muted small">{fuel.source === 'MINISTRY' ? 'Ministarstvo gospodarstva' : 'Ručni unos'}</div>
              </div>
              <div className="muted small num" style={{ textAlign: 'right' }}>
                od {formatDate(fuel.validFrom)}
                <br />
                <button className="btn ghost small" style={{ padding: '2px 0' }} onClick={() => run(() => deleteFuelPrice(fuel.id), 'Cijena uklonjena')}>
                  Ukloni
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
      <form className="fields" style={{ marginTop: 14 }} onSubmit={handleSubmit}>
        <label className="field">
          Vrijedi od
          <input type="date" id="fuel-from" value={validFrom} required onChange={(event) => setValidFrom(event.target.value)} />
        </label>
        <label className="field">
          Cijena, €/L
          <input id="fuel-price" inputMode="decimal" placeholder="1,84" value={price} required onChange={(event) => setPrice(event.target.value)} />
        </label>
        <button className="btn primary" type="submit">Dodaj cijenu</button>
      </form>
      {error && <p className="form-error" role="alert" style={{ marginTop: 10 }}>{error}</p>}
    </section>
  )
}

function RouteCard() {
  const { state, reload } = useLoad((signal) => getRouteDistances(signal))
  const [validFrom, setValidFrom] = useState(todayIso)
  const [km, setKm] = useState('')
  const [error, setError] = useState<string | null>(null)
  const toast = useToast()

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    const value = parseDecimal(km)
    if (value === null) {
      setError('Upiši kilometre, npr. 75 ili 78,5.')
      return
    }
    try {
      await addRouteDistance(validFrom, value)
      setKm('')
      setError(null)
      toast('Kilometri spremljeni')
      reload()
    } catch (reason) {
      setError(userMessage(reason))
    }
  }

  const distances = state.status === 'ready' ? [...state.data].reverse() : []
  return (
    <section className="card span-6">
      <h2>Relacija Ivanić-Grad - Zagreb</h2>
      {state.status === 'loading' && <Loading />}
      {state.status === 'failed' && <LoadFailed error={state.error} onRetry={reload} />}
      {state.status === 'ready' && (
        <div className="list">
          {distances.map((distance, index) => (
            <div className="li" key={distance.validFrom}>
              <div>
                <b className="num">{decimal(distance.roundTripKm, 1)} km</b> <span className="muted">povratno</span>
                <div className="muted small">{index === 0 ? 'trenutno' : 'ranije'}, jedan smjer {decimal(distance.roundTripKm / 2, 1)} km</div>
              </div>
              <span className="muted small num">od {formatDate(distance.validFrom)}</span>
            </div>
          ))}
        </div>
      )}
      <form className="fields" style={{ marginTop: 14 }} onSubmit={handleSubmit}>
        <label className="field">
          Vrijedi od
          <input type="date" id="route-from" value={validFrom} required onChange={(event) => setValidFrom(event.target.value)} />
        </label>
        <label className="field">
          Km povratno
          <input id="route-km" inputMode="decimal" placeholder="75" value={km} required onChange={(event) => setKm(event.target.value)} />
        </label>
        <button className="btn primary" type="submit">Spremi kilometre</button>
      </form>
      <p className="muted small" style={{ marginTop: 10 }}>Za jedan dan s drukčijom rutom upiši kilometre u kalendaru.</p>
      {error && <p className="form-error" role="alert" style={{ marginTop: 10 }}>{error}</p>}
    </section>
  )
}

function VehiclesCard() {
  const { state, reload } = useLoad((signal) => getVehicles(signal))
  return (
    <section className="card span-6">
      <h2>Vozila</h2>
      {state.status === 'loading' && <Loading />}
      {state.status === 'failed' && <LoadFailed error={state.error} onRetry={reload} />}
      {state.status === 'ready' && (
        <div className="stack-v">
          {state.data.map((vehicle) => <VehicleRow key={vehicle.id} vehicle={vehicle} onSaved={reload} />)}
        </div>
      )}
    </section>
  )
}

function VehicleRow({ vehicle, onSaved }: { vehicle: VehicleResponse; onSaved: () => void }) {
  const current = vehicle.consumptions.at(-1)
  const [validFrom, setValidFrom] = useState(todayIso)
  const [liters, setLiters] = useState('')
  const [error, setError] = useState<string | null>(null)
  const toast = useToast()

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    const value = parseDecimal(liters)
    if (value === null) {
      setError('Upiši potrošnju, npr. 4,1.')
      return
    }
    try {
      await addConsumption(vehicle.id, validFrom, value)
      setLiters('')
      setError(null)
      toast('Potrošnja spremljena')
      onSaved()
    } catch (reason) {
      setError(userMessage(reason))
    }
  }

  return (
    <div className="stack-v" style={{ paddingBottom: 14, borderBottom: '1px solid var(--line)' }}>
      <div className="split">
        <div>
          <b>{vehicle.name}</b>
          <div className="muted small">
            {PERSON[vehicle.owner]} · dizel · ENC {vehicle.tollProfile === 'PREPAID' ? 'prepaid' : 'standardni'}
          </div>
        </div>
        {current && (
          <div style={{ textAlign: 'right' }}>
            <b className="num">{decimal(current.litersPer100km, 1)} L/100 km</b>
            <div className="muted small">od {formatDate(current.validFrom)}</div>
          </div>
        )}
      </div>
      <form className="fields" onSubmit={handleSubmit}>
        <label className="field">
          Vrijedi od
          <input type="date" id={`consumption-from-${vehicle.id}`} value={validFrom} required onChange={(event) => setValidFrom(event.target.value)} />
        </label>
        <label className="field">
          L/100 km
          <input id={`consumption-${vehicle.id}`} inputMode="decimal" placeholder={current ? decimal(current.litersPer100km, 1) : '4,0'}
            value={liters} required onChange={(event) => setLiters(event.target.value)} />
        </label>
        <button className="btn" type="submit">Spremi</button>
      </form>
      {error && <p className="form-error" role="alert">{error}</p>}
    </div>
  )
}

function TollCard() {
  const { state, reload } = useLoad((signal) => getTollTariffs(signal))
  return (
    <section className="card span-6">
      <h2>ENC po prolasku</h2>
      {state.status === 'loading' && <Loading />}
      {state.status === 'failed' && <LoadFailed error={state.error} onRetry={reload} />}
      {state.status === 'ready' && (
        <div className="table-wrap">
          <table className="t">
            <thead>
              <tr>
                <th>Uređaj</th>
                <th className="n">Osnovica</th>
                <th className="n">Popust</th>
                <th className="n">Sezona</th>
                <th className="n">Danas</th>
              </tr>
            </thead>
            <tbody>
              {state.data.map((tariff) => (
                <tr key={`${tariff.profile}-${tariff.validFrom}`}>
                  <td>{tariff.profile === 'PREPAID' ? 'Kolega, prepaid' : 'Ja, standardni'}</td>
                  <td className="n">{eur(tariff.baseOneWay)}</td>
                  <td className="n">{decimal(tariff.discount * 100, 2)} %</td>
                  <td className="n">{tariff.seasonalDiscount ? `${decimal(tariff.seasonalDiscount * 100, 2)} %` : '-'}</td>
                  <td className="n">{eur(tariff.perPassToday)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <p className="muted small" style={{ marginTop: 10 }}>Sezonski popust vrijedi od 1. 11. do 31. 3. HAC nema API, pa se tarife mijenjaju u bazi.</p>
    </section>
  )
}
