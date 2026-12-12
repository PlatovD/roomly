import { useState } from 'react'
import { api } from '../api'
import { useCollection } from '../useCollection'

const EMPTY = { fullName: '', email: '', department: '' }

export default function UsersPage() {
  const { items, error, loading, reload } = useCollection('/users')
  const [form, setForm] = useState(EMPTY)
  const [formError, setFormError] = useState('')
  const [busy, setBusy] = useState(false)

  const update = (key) => (event) => setForm({ ...form, [key]: event.target.value })

  async function submit(event) {
    event.preventDefault()
    setBusy(true)
    setFormError('')
    try {
      await api.post('/users', {
        fullName: form.fullName,
        email: form.email,
        department: form.department || null,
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
    if (!window.confirm('Удалить пользователя?')) {
      return
    }
    try {
      await api.delete(`/users/${id}`)
      await reload()
    } catch (e) {
      setFormError(e.message)
    }
  }

  return (
    <section className="page">
      <header className="page-head">
        <div>
          <p className="eyebrow">Users</p>
          <h2>Пользователи</h2>
        </div>
        <span className="count">{items.length}</span>
      </header>

      <div className="split">
        <form className="card form" onSubmit={submit}>
          <h3>Новый пользователь</h3>
          <label className="field">
            <span>Имя</span>
            <input value={form.fullName} onChange={update('fullName')} required />
          </label>
          <label className="field">
            <span>Email</span>
            <input type="email" value={form.email} onChange={update('email')} required />
          </label>
          <label className="field">
            <span>Отдел</span>
            <input value={form.department} onChange={update('department')} />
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
          {items.map((user) => (
            <article className="row" key={user.id}>
              <div>
                <strong>{user.fullName}</strong>
                <p className="meta">
                  {user.email}
                  {user.department ? ` · ${user.department}` : ''}
                </p>
              </div>
              <button type="button" className="ghost danger" onClick={() => remove(user.id)}>
                Удалить
              </button>
            </article>
          ))}
        </div>
      </div>
    </section>
  )
}
