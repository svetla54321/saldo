import { useEffect, type ReactNode } from 'react'
import { CloseIcon } from './icons'

interface DrawerProps {
  title: string
  subtitle?: ReactNode
  onClose: () => void
  children: ReactNode
}

export function Drawer({ title, subtitle, onClose, children }: DrawerProps) {
  useEffect(() => {
    const handleKey = (event: KeyboardEvent) => {
      if (event.key === 'Escape') onClose()
    }
    document.addEventListener('keydown', handleKey)
    return () => document.removeEventListener('keydown', handleKey)
  }, [onClose])

  return (
    <>
      <div className="drawer-scrim" onClick={onClose} />
      <aside className="drawer" role="dialog" aria-modal="true" aria-labelledby="drawer-title">
        <div className="split" style={{ alignItems: 'start', flexWrap: 'nowrap' }}>
          <div>
            <h3 id="drawer-title">{title}</h3>
            {subtitle && <div className="muted small">{subtitle}</div>}
          </div>
          <button className="icon-btn" onClick={onClose} aria-label="Zatvori">
            <CloseIcon />
          </button>
        </div>
        {children}
      </aside>
    </>
  )
}
