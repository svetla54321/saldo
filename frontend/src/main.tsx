import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router'
import './index.css'
import App from './App.tsx'
import { ErrorBoundary } from './ErrorBoundary.tsx'
import { AuthGate } from './features/auth/AuthGate.tsx'
import { log } from './logger.ts'
import { ToastProvider } from './shared/Toast.tsx'

createRoot(document.getElementById('root')!, {
  onCaughtError(error, errorInfo) {
    log.error('Render error caught by boundary', error, { componentStack: errorInfo.componentStack })
  },
  onUncaughtError(error, errorInfo) {
    log.error('Render error not caught by any boundary', error, { componentStack: errorInfo.componentStack })
  },
}).render(
  <StrictMode>
    <ErrorBoundary>
      <BrowserRouter>
        <ToastProvider>
          <AuthGate>
            <App />
          </AuthGate>
        </ToastProvider>
      </BrowserRouter>
    </ErrorBoundary>
  </StrictMode>,
)
