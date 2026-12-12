import { useState } from 'react'
import { formatTime } from '../format'
import { useCollection } from '../useCollection'

const HOUR_HEIGHT = 56
const DEFAULT_START = 8
const DEFAULT_END = 20

const minutesOf = (value) => {
  const date = new Date(value)
  return date.getHours() * 60 + date.getMinutes()
}

const today = () => new Date().toLocaleDateString('sv-SE')

export default function SchedulePage() {
  const rooms = useCollection('/rooms')
  const bookings = useCollection('/bookings')
  const users = useCollection('/users')

  const [selectedRoomId, setSelectedRoomId] = useState('')
  const [date, setDate] = useState(today())

  const roomId = selectedRoomId || rooms.items[0]?.id || ''
  const room = rooms.items.find((item) => item.id === roomId)
  const userName = (id) => users.items.find((user) => user.id === id)?.fullName || ''

  const dayBookings = bookings.items
    .filter((booking) => booking.roomId === roomId)
    .filter((booking) => booking.status === 'ACTIVE')
    .filter((booking) => booking.startTime.startsWith(date))
    .sort((a, b) => a.startTime.localeCompare(b.startTime))

  const startHour = Math.min(
    DEFAULT_START,
    ...dayBookings.map((booking) => new Date(booking.startTime).getHours()),
  )
  const endHour = Math.max(
    DEFAULT_END,
    ...dayBookings.map((booking) => Math.ceil(minutesOf(booking.endTime) / 60)),
  )
  const hours = Array.from({ length: endHour - startHour + 1 }, (_, index) => startHour + index)
  const trackHeight = hours.length * HOUR_HEIGHT

  const formatDay = new Date(`${date}T12:00:00`).toLocaleDateString('ru-RU', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
  })

  const shiftDay = (delta) => {
    const next = new Date(`${date}T12:00:00`)
    next.setDate(next.getDate() + delta)
    setDate(next.toLocaleDateString('sv-SE'))
  }

  const error = rooms.error || bookings.error || users.error
  const loading = rooms.loading || bookings.loading || users.loading

  return (
    <section className="page">
      <header className="page-head">
        <div>
          <p className="eyebrow">Schedule</p>
          <h2>Расписание комнаты</h2>
        </div>
        <span className="count">{dayBookings.length}</span>
      </header>

      <div className="schedule-bar">
        <label className="field">
          <span>Комната</span>
          <select value={roomId} onChange={(event) => setSelectedRoomId(event.target.value)}>
            {rooms.items.map((item) => (
              <option key={item.id} value={item.id}>
                {item.name}
              </option>
            ))}
          </select>
        </label>

        <label className="field">
          <span>Дата</span>
          <input type="date" value={date} onChange={(event) => setDate(event.target.value)} />
        </label>

        <div className="schedule-nav">
          <button type="button" className="ghost" onClick={() => shiftDay(-1)}>
            ← День
          </button>
          <button type="button" className="ghost" onClick={() => setDate(today())}>
            Сегодня
          </button>
          <button type="button" className="ghost" onClick={() => shiftDay(1)}>
            День →
          </button>
        </div>
      </div>

      <div className="card schedule-card">
        <div className="schedule-summary">
          <strong>{room ? room.name : 'Нет комнат'}</strong>
          <span>{formatDay}</span>
        </div>

        {error && <p className="error">{error}</p>}
        {loading && <p className="empty">Загружаю…</p>}

        {!loading && !room && <p className="empty">Сначала добавьте комнату</p>}

        {!loading && room && (
          <div className="schedule-grid" style={{ gridTemplateRows: `${trackHeight}px` }}>
            <div className="schedule-hours" style={{ height: trackHeight }}>
              {hours.map((hour) => (
                <div className="schedule-hour" key={hour}>
                  {String(hour).padStart(2, '0')}:00
                </div>
              ))}
            </div>

            <div className="schedule-track" style={{ height: trackHeight }}>
              {hours.map((hour, index) => (
                <div
                  className="schedule-line"
                  key={hour}
                  style={{ top: index * HOUR_HEIGHT }}
                />
              ))}

              {!dayBookings.length && <p className="schedule-empty">На этот день броней нет</p>}

              {dayBookings.map((booking) => {
                const start = Math.max(minutesOf(booking.startTime), startHour * 60)
                const end = Math.min(minutesOf(booking.endTime), endHour * 60)
                const top = ((start - startHour * 60) / 60) * HOUR_HEIGHT
                const height = Math.max(24, ((end - start) / 60) * HOUR_HEIGHT - 3)
                return (
                  <div className="schedule-event" key={booking.id} style={{ top, height }}>
                    <strong>{booking.title}</strong>
                    <span>
                      {formatTime(booking.startTime)} — {formatTime(booking.endTime)}
                    </span>
                    {userName(booking.userId) && <span>{userName(booking.userId)}</span>}
                  </div>
                )
              })}
            </div>
          </div>
        )}
      </div>
    </section>
  )
}
