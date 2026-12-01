import { useState, type FormEvent } from 'react'
import { userMessage } from '../../api/client'
import { login } from '../../api/endpoints'

export function LoginPage({ onSignedIn }: { onSignedIn: () => void }) {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [pending, setPending] = useState(false)

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setPending(true)
    setError(null)
    try {
      await login(username, password)
      onSignedIn()
    } catch (error) {
      setError(userMessage(error))
      setPending(false)
    }
  }

  return (
    <main className="login">
      <form className="card login-card stack-v" onSubmit={handleSubmit}>
        <div className="brand">
          <b>Saldo</b>
          <span className="sign">A3 Ivanić-Grad - Zagreb</span>
        </div>
        <label className="field">
          Korisničko ime
          <input id="username" autoComplete="username" value={username} required autoFocus
            onChange={(event) => setUsername(event.target.value)} />
        </label>
        <label className="field">
          Lozinka
          <input id="password" type="password" autoComplete="current-password" value={password} required
            onChange={(event) => setPassword(event.target.value)} />
        </label>
        <button className="btn primary" type="submit" disabled={pending}>
          {pending ? 'Prijava...' : 'Prijava'}
        </button>
        {error && <p className="form-error" role="alert">{error}</p>}
      </form>
    </main>
  )
}
