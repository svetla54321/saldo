import { useEffect, useState, type ReactNode } from 'react'
import { ApiError, setSignedOutHandler } from '../../api/client'
import { getCurrentUser } from '../../api/endpoints'
import { LoadFailed, Loading } from '../../shared/LoadState'
import { useLoad } from '../../shared/useLoad'
import { LoginPage } from './LoginPage'

const MAX_WAKE_ATTEMPTS = 30
const WAKING_STATUSES = new Set([0, 502, 503, 504])

function isWaking(error: unknown) {
  return error instanceof ApiError && WAKING_STATUSES.has(error.status)
}

export function AuthGate({ children }: { children: ReactNode }) {
  const [signedOut, setSignedOut] = useState(false)
  const { state, reload } = useLoad(getCurrentUser)

  const [wakeAttempts, setWakeAttempts] = useState(0)
  const waking = state.status === 'failed' && isWaking(state.error) && wakeAttempts < MAX_WAKE_ATTEMPTS

  useEffect(() => {
    setSignedOutHandler(() => setSignedOut(true))
  }, [])

  useEffect(() => {
    if (!waking) return
    const timer = window.setTimeout(() => {
      setWakeAttempts((attempts) => attempts + 1)
      reload()
    }, 3000)
    return () => window.clearTimeout(timer)
  }, [waking, reload])

  function handleSignedIn() {
    setSignedOut(false)
    reload()
  }

  if (signedOut) return <LoginPage onSignedIn={handleSignedIn} />
  if (state.status === 'ready') return children

  return (
    <main className="login">
      <div className="login-card stack-v">
        {(state.status === 'loading' || waking) && (
          <>
            <Loading />
            <p className="muted small">Prvo otvaranje nakon pauze može potrajati do minute.</p>
          </>
        )}
        {state.status === 'failed' && !waking && <LoadFailed error={state.error} onRetry={reload} />}
      </div>
    </main>
  )
}
