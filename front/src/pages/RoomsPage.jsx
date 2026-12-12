import { useState } from 'react'
import { api } from '../api'
import { useCollection } from '../useCollection'

const EMPTY = { name: '', capacity: '6', floor: '1' }

export default function RoomsPage() {
  const { items, error, loading, reload } = useCollection('/rooms')
  const [form, setForm] = useState(EMPTY)
  const [formError, setFormError] = useState('')
  const [busy, setBusy] = useState(false)

  const update = (key) => (event) => setForm({ ...form, [key]: event.target.value })

  async function submit(event) {
    event.preventDefault()
    setBusy(true)
    setFormError('')
    try {
      await api.post('/rooms', {
        name: form.name,
        capacity: Number(form.capacity),
        floor: Number(form.floor),
      })
      setForm(EMPTY)
      await reload()
    } catch (e) {
      setFormError(e.message)
    } finally {
      setBusy(false)
    }
  }

  async function remove(id) {
    if (!window.confirm('Удалить комнату?')) {
      return
    }
    try {
      await api.delete(`/rooms/${id}`)
      await reload()
    } catch (e) {
      setFormError(e.message)
    }
  }

  return (
    <section className="page">
      <header className="page-head">
        <div>
          <p className="eyebrow">Rooms</p>
          <h2>Переговорные комнаты</h2>
        </div>
        <span className="count">{items.length}</span>
      </header>

      <div className="split">
        <form className="card form" onSubmit={submit}>
          <h3>Новая комната</h3>
          <label className="field">
            <span>Название</span>
            <input value={form.name} onChange={update('name')} required />
          </label>
          <label className="field">
            <span>Вместимость</span>
            <input type="number" min="1" value={form.capacity} onChange={update('capacity')} required />
          </label>
          <label className="field">
            <span>Этаж</span>
            <input type="number" value={form.floor} onChange={update('floor')} required />
          </label>
          {(formError || error) && <p className="error">{formError || error}</p>}
          <button className="primary" disabled={busy}>
            {busy ? 'Сохраняю…' : 'Добавить'}
          </button>
        </form>

        <div className="card list">
          <div className="list-head">
            <span>Список</span>
            <span>{loading ? '…' : items.length}</span>
          </div>
          {!loading && !items.length && <p className="empty">Пока пусто</p>}
          {items.map((room) => (
            <article className="row" key={room.id}>
              <div>
                <strong>{room.name}</strong>
                <p className="meta">
                  Этаж {room.floor} · {room.capacity} мест
                </p>
              </div>
              <button type="button" className="ghost danger" onClick={() => remove(room.id)}>
                Удалить
              </button>
            </article>
          ))}
        </div>
      </div>
    </section>
  )
}
