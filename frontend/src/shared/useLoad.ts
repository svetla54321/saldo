import { useCallback, useEffect, useRef, useState } from 'react'
import { log } from '../logger'

type LoadState<T> = { status: 'loading' } | { status: 'failed'; error: unknown } | { status: 'ready'; data: T }

export function useLoad<T>(load: (signal: AbortSignal) => Promise<T>, key = '') {
  const [state, setState] = useState<LoadState<T>>({ status: 'loading' })
  const [attempt, setAttempt] = useState(0)
  const latestLoad = useRef(load)

  useEffect(() => {
    latestLoad.current = load
  })

  useEffect(() => {
    const controller = new AbortController()
    latestLoad.current(controller.signal)
      .then((data) => setState({ status: 'ready', data }))
      .catch((error) => {
        if (controller.signal.aborted) return
        log.warn('Loading failed', { error })
        setState({ status: 'failed', error })
      })
    return () => controller.abort()
  }, [key, attempt])

  const reload = useCallback(() => setAttempt((current) => current + 1), [])

  return { state, reload }
}
