import type { ReactNode } from 'react'
import { NavLink, Navigate, Route, Routes } from 'react-router'
import { CalendarPage } from './features/calendar/CalendarPage'
import { OverviewPage } from './features/overview/OverviewPage'
import { PricesPage } from './features/prices/PricesPage'
import { SettingsPage } from './features/settings/SettingsPage'
import { SettlementsPage } from './features/settlements/SettlementsPage'
import { CalendarIcon, OverviewIcon, PumpIcon, SettingsIcon, SwapIcon } from './shared/icons'

const PAGES: { path: string; label: string; icon: ReactNode }[] = [
  { path: '/', label: 'Pregled', icon: <OverviewIcon /> },
  { path: '/kalendar', label: 'Kalendar', icon: <CalendarIcon /> },
  { path: '/cijene', label: 'Cijene', icon: <PumpIcon /> },
  { path: '/poravnanja', label: 'Poravnanja', icon: <SwapIcon /> },
  { path: '/postavke', label: 'Postavke', icon: <SettingsIcon /> },
]

function NavLinks() {
  return PAGES.map((page) => (
    <NavLink key={page.path} to={page.path} end={page.path === '/'}>
      {page.icon}
      <span>{page.label}</span>
    </NavLink>
  ))
}

export default function App() {
  return (
    <div className="app">
      <aside className="side">
        <div className="brand">
          <b>Saldo</b>
          <span className="sign">A3 Ivanić-Grad - Zagreb</span>
        </div>
        <nav className="nav" aria-label="Glavna navigacija">
          <NavLinks />
        </nav>
        <div className="side-foot">Gorivo i ENC dijele se 50 : 50.</div>
      </aside>
      <main className="main">
        <div className="wrap">
          <Routes>
            <Route path="/" element={<OverviewPage />} />
            <Route path="/kalendar" element={<CalendarPage />} />
            <Route path="/cijene" element={<PricesPage />} />
            <Route path="/poravnanja" element={<SettlementsPage />} />
            <Route path="/postavke" element={<SettingsPage />} />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </div>
      </main>
      <nav className="tabbar" aria-label="Glavna navigacija">
        <NavLinks />
      </nav>
    </div>
  )
}
