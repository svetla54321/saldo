import { userMessage } from '../api/client'

export function Loading() {
  return <div className="skeleton" aria-label="Učitavanje" />
}

export function LoadFailed({ error, onRetry }: { error: unknown; onRetry: () => void }) {
  return (
    <div className="state" role="alert">
      <span>{userMessage(error)}</span>
      <button className="btn" onClick={onRetry}>
        Pokušaj ponovno
      </button>
    </div>
  )
}
