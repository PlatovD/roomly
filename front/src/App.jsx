import { useEffect, useState } from 'react'
import AssistantPage from './pages/AssistantPage'
import BookingsPage from './pages/BookingsPage'
import EquipmentPage from './pages/EquipmentPage'
import RoomsPage from './pages/RoomsPage'
import SchedulePage from './pages/SchedulePage'
import UsersPage from './pages/UsersPage'
import './App.css'

const STORAGE_KEY = 'roomly.front.page'

const TABS = [
  { id: 'rooms', label: 'Комнаты', component: RoomsPage },
  { id: 'users', label: 'Пользователи', component: UsersPage },
  { id: 'equipment', label: 'Оборудование', component: EquipmentPage },
  { id: 'bookings', label: 'Брони', component: BookingsPage },
  { id: 'schedule', label: 'Расписание', component: SchedulePage },
  { id: 'assistant', label: 'AI', component: AssistantPage },
]

const isTab = (id) => TABS.some((tab) => tab.id === id)

function initialTab() {
  const hash = window.location.hash.replace('#', '')
  if (isTab(hash)) {
    return hash
  }

  try {
    const saved = window.localStorage.getItem(STORAGE_KEY)
    if (isTab(saved)) {
      return saved
    }
  } catch {
    // localStorage может быть недоступен
  }

  return 'rooms'
}

export default function App() {
  const [activeId, setActiveId] = useState(initialTab)
  const active = TABS.find((tab) => tab.id === activeId) ?? TABS[0]
  const Page = active.component

  useEffect(() => {
    try {
      window.localStorage.setItem(STORAGE_KEY, activeId)
    } catch {
      // localStorage может быть недоступен
    }

    const target = `#${activeId}`
    if (window.location.hash !== target) {
      window.history.replaceState(null, '', target)
    }
  }, [activeId])

  return (
    <div className="app">
      <header className="topbar">
        <div className="brand">
          <span className="brand-mark">R</span>
          <div className="brand-text">
            <strong>ROOMLY</strong>
            <span>workspace scheduling</span>
          </div>
        </div>

        <nav className="tabs" aria-label="Разделы">
          {TABS.map((tab) => (
            <button
              key={tab.id}
              type="button"
              className={tab.id === activeId ? 'tab active' : 'tab'}
              onClick={() => setActiveId(tab.id)}
            >
              {tab.label}
            </button>
          ))}
        </nav>

        <a className="docs-link" href="/docs" target="_blank" rel="noreferrer">
          API docs
        </a>
      </header>

      <main className="content">
        <Page />
      </main>

      <footer className="footer">
        <span>Roomly · учебный проект</span>
        <span>API v1</span>
      </footer>
    </div>
  )
}
