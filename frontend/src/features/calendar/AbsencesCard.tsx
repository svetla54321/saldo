import { useState, type FormEvent } from 'react'
import { userMessage } from '../../api/client'
import { createAbsence, deleteAbsence, getAbsences } from '../../api/endpoints'
import type { AbsenceType, Person } from '../../api/types'
import { formatDate } from '../../shared/format'
import { LoadFailed, Loading } from '../../shared/LoadState'
import { ABSENCE, PERSON } from '../../shared/labels'
import { useToast } from '../../shared/toastContext'
import { useLoad } from '../../shared/useLoad'

export function AbsencesCard({ onChanged }: { onChanged: () => void }) {
  const { state, reload } = useLoad((signal) => getAbsences(signal))
  const [from, setFrom] = useState('')
  const [to, setTo] = useState('')
  const [type, setType] = useState<AbsenceType>('VACATION')
  const [person, setPerson] = useState<Person>('ME')
  const [error, setError] = useState<string | null>(null)
  const toast = useToast()

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    try {
      await createAbsence({ person, type, startDate: from, endDate: to || from, note: null })
      setFrom('')
      setTo('')
      setError(null)
      toast('Odsutnost dodana')
      reload()
      onChanged()
    } catch (reason) {
      setError(userMessage(reason))
    }
  }

  async function handleDelete(id: number) {
    try {
      await deleteAbsence(id)
      toast('Odsutnost uklonjena')
      reload()
      onChanged()
    } catch (reason) {
      toast(userMessage(reason))
    }
  }

  return (
    <section className="card">
      <h2>Odsutnosti</h2>
      {state.status === 'loading' && <Loading />}
      {state.status === 'failed' && <LoadFailed error={state.error} onRetry={reload} />}
      {state.status === 'ready' && (
        <div className="list">
          {state.data.length === 0 && <p className="muted">Nema unesenih odsutnosti. Godišnji, bolovanje ili rad od kuće dodaj ispod.</p>}
          {state.data.map((absence) => (
            <div className="li" key={absence.id}>
              <div>
                <b>{ABSENCE[absence.type]}</b> <span className="muted">· {PERSON[absence.person]}</span>
                <div className="muted small">{formatDate(absence.startDate)} - {formatDate(absence.endDate)}</div>
              </div>
              <button className="btn ghost" onClick={() => handleDelete(absence.id)}>Ukloni</button>
            </div>
          ))}
        </div>
      )}
      <form className="fields" style={{ marginTop: 14 }} onSubmit={handleSubmit}>
        <label className="field">
          Od
          <input type="date" id="absence-from" required value={from} onChange={(event) => setFrom(event.target.value)} />
        </label>
        <label className="field">
          Do
          <input type="date" id="absence-to" value={to} min={from} onChange={(event) => setTo(event.target.value)} />
        </label>
        <label className="field">
          Vrsta
          <select id="absence-type" value={type} onChange={(event) => setType(event.target.value as AbsenceType)}>
            {(Object.keys(ABSENCE) as AbsenceType[]).map((key) => <option key={key} value={key}>{ABSENCE[key]}</option>)}
          </select>
        </label>
        <label className="field">
          Tko
          <select id="absence-person" value={person} onChange={(event) => setPerson(event.target.value as Person)}>
            <option value="ME">Ja</option>
            <option value="COLLEAGUE">Kolega</option>
          </select>
        </label>
        <button className="btn primary" type="submit">Dodaj odsutnost</button>
      </form>
      {error && <p className="form-error" role="alert" style={{ marginTop: 10 }}>{error}</p>}
    </section>
  )
}
