import { Component, type ReactNode } from 'react'

interface Props {
  children: ReactNode
}

interface State {
  hasError: boolean
}

export class ErrorBoundary extends Component<Props, State> {
  state: State = { hasError: false }

  static getDerivedStateFromError(): State {
    return { hasError: true }
  }

  render() {
    if (this.state.hasError) {
      return (
        <div className="state" role="alert" style={{ margin: 24 }}>
          <span>Prikaz se srušio. Osvježi stranicu.</span>
          <button className="btn" onClick={() => window.location.reload()}>
            Osvježi
          </button>
        </div>
      )
    }
    return this.props.children
  }
}
