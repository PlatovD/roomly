import { useState } from 'react'
import { api } from '../api'
import { useCollection } from '../useCollection'

const EMPTY = { name: '', inventoryNumber: '', roomId: '', status: 'WORKING' }

const STATUS_LABEL = {
  WORKING: 'рабочее',
  BROKEN: 'сломано',
  MAINTENANCE: 'обслуживание',
}

export default function EquipmentPage() {
  const { items, error, loading, reload } = useCollection('/equipment')
  const rooms = useCollection('/rooms')
  const [form, setForm] = useState(EMPTY)
  const [formError, setFormError] = useState('')
  const [busy, setBusy] = useState(false)

  const update = (key) => (event) => setForm({ ...form, [key]: event.target.value })

  async function submit(event) {
    event.preventDefault()
    setBusy(true)
    setFormError('')
    try {
      await api.post('/equipment', {
        name: form.name,
        inventoryNumber: form.inventoryNumber,
        roomId: form.roomId || null,
        status: form.status,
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
    if (!window.confirm('Удалить оборудование?')) {
      return
    }
    try {
      await api.delete(`/equipment/${id}`)
      await reload()
    } catch (e) {
      setFormError(e.message)
    }
  }

  const roomName = (roomId) => rooms.items.find((room) => room.id === roomId)?.name

  return (
    <section className="page">
      <header className="page-head">
        <div>
          <p className="eyebrow">Equipment</p>
          <h2>Оборудование</h2>
        </div>
        <span className="count">{items.length}</span>
      </header>

      <div className="split">
        <form className="card form" onSubmit={submit}>
          <h3>Новое оборудование</h3>
          <label className="field">
            <span>Название</span>
            <input value={form.name} onChange={update('name')} required />
          </label>
          <label className="field">
            <span>Инвентарный номер</span>
            <input value={form.inventoryNumber} onChange={update('inventoryNumber')} required />
          </label>
          <label className="field">
            <span>Комната</span>
            <select value={form.roomId} onChange={update('roomId')}>
              <option value="">Без комнаты</option>
              {rooms.items.map((room) => (
                <option key={room.id} value={room.id}>
                  {room.name}
                </option>
              ))}
            </select>
          </label>
          <label className="field">
            <span>Состояние</span>
            <select value={form.status} onChange={update('status')}>
              {Object.entries(STATUS_LABEL).map(([value, label]) => (
                <option key={value} value={value}>
                  {label}
                </option>
              ))}
            </select>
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
          {items.map((item) => (
            <article className="row" key={item.id}>
              <div>
                <strong>{item.name}</strong>
                <p className="meta">
                  {item.inventoryNumber}
                  {item.roomId ? ` · ${roomName(item.roomId) || 'комната'}` : ' · без комнаты'}
                </p>
              </div>
              <div className="row-actions">
                <span className={`badge ${item.status.toLowerCase()}`}>
                  {STATUS_LABEL[item.status] || item.status}
                </span>
                <button type="button" className="ghost danger" onClick={() => remove(item.id)}>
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
