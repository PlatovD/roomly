import { useState } from 'react'
import { api } from '../api'
import { formatDateTime, toApiDateTime } from '../format'
import { useCollection } from '../useCollection'

const EMPTY = { roomId: '', userId: '', title: '', start: '', end: '' }

export default function BookingsPage() {
  const bookings = useCollection('/bookings')
  const rooms = useCollection('/rooms')
  const users = useCollection('/users')
  const [form, setForm] = useState(EMPTY)
  const [formError, setFormError] = useState('')
  const [busy, setBusy] = useState(false)

  const update = (key) => (event) => setForm({ ...form, [key]: event.target.value })

  async function submit(event) {
    event.preventDefault()
    setBusy(true)
    setFormError('')
    try {
      await api.post('/bookings', {
        roomId: form.roomId,
        userId: form.userId,
        title: form.title,
        startTime: toApiDateTime(form.start),
        endTime: toApiDateTime(form.end),
      })
      setForm(EMPTY)
      await bookings.reload()
    } catch (e) {
      setFormError(e.message)
    } finally {
      setBusy(false)
    }
  }

  async function cancel(id) {
    try {
      await api.post(`/bookings/${id}/cancel`, {})
      await bookings.reload()
    } catch (e) {
      setFormError(e.message)
    }
  }

  async function remove(id) {
    if (!window.confirm('Удалить бронирование?')) {
      return
    }
    try {
      await api.delete(`/bookings/${id}`)
      await bookings.reload()
    } catch (e) {
      setFormError(e.message)
    }
  }

  const roomName = (id) => rooms.items.find((room) => room.id === id)?.name || 'комната'
  const userName = (id) => users.items.find((user) => user.id === id)?.fullName || 'пользователь'

  return (
    <section className="page">
      <header className="page-head">
        <div>
          <p className="eyebrow">Bookings</p>
          <h2>Бронирования</h2>
        </div>
        <span className="count">{bookings.items.length}</span>
      </header>

      <div className="split">
        <form className="card form" onSubmit={submit}>
          <h3>Новая бронь</h3>
          <label className="field">
            <span>Комната</span>
            <select value={form.roomId} onChange={update('roomId')} required>
              <option value="">Выберите комнату</option>
              {rooms.items.map((room) => (
                <option key={room.id} value={room.id}>
                  {room.name}
                </option>
              ))}
            </select>
          </label>
          <label className="field">
            <span>Пользователь</span>
            <select value={form.userId} onChange={update('userId')} required>
              <option value="">Выберите пользователя</option>
              {users.items.map((user) => (
                <option key={user.id} value={user.id}>
                  {user.fullName}
                </option>
              ))}
            </select>
          </label>
          <label className="field">
            <span>Название</span>
            <input value={form.title} onChange={update('title')} required />
          </label>
          <label className="field">
            <span>Начало</span>
            <input type="datetime-local" value={form.start} onChange={update('start')} required />
          </label>
          <label className="field">
            <span>Конец</span>
            <input type="datetime-local" value={form.end} onChange={update('end')} required />
          </label>
          {(formError || bookings.error) && <p className="error">{formError || bookings.error}</p>}
          <button className="primary" disabled={busy}>
            {busy ? 'Сохраняю…' : 'Забронировать'}
          </button>
        </form>

        <div className="card list">
          <div className="list-head">
            <span>Расписание</span>
            <span>{bookings.loading ? '…' : bookings.items.length}</span>
          </div>
          {!bookings.loading && !bookings.items.length && <p className="empty">Пока пусто</p>}
          {bookings.items.map((booking) => (
            <article className="row" key={booking.id}>
              <div>
                <strong>{booking.title}</strong>
                <p className="meta">
                  {roomName(booking.roomId)} · {userName(booking.userId)}
                </p>
                <p className="meta">
                  {formatDateTime(booking.startTime)} — {formatDateTime(booking.endTime)}
                </p>
              </div>
              <div className="row-actions">
                <span className={`badge ${booking.status.toLowerCase()}`}>
                  {booking.status === 'ACTIVE' ? 'активна' : 'отменена'}
                </span>
                {booking.status === 'ACTIVE' && (
                  <button type="button" className="ghost" onClick={() => cancel(booking.id)}>
                    Отменить
                  </button>
                )}
                <button type="button" className="ghost danger" onClick={() => remove(booking.id)}>
                  Удалить
                </button>
              </div>
            </article>
          ))}
        </div>
      </div>
    </section>
  )
}
