import { useEffect, useState } from 'react'
import Markdown from 'react-markdown'
import remarkGfm from 'remark-gfm'
import { api } from '../api'

const SUGGESTIONS = [
  'Как создать бронь через API?',
  'Какие есть эндпоинты?',
  'Как запустить проект?',
]

const HISTORY_KEY = 'roomly.assistant.history'
const HISTORY_LIMIT = 10
const MESSAGE_LIMIT = 8000

function readHistory() {
  try {
    const raw = window.localStorage.getItem(HISTORY_KEY)
    if (!raw) {
      return []
    }
    const parsed = JSON.parse(raw)
    if (!Array.isArray(parsed)) {
      return []
    }
    return parsed
      .filter((message) => message
        && (message.role === 'user' || message.role === 'assistant')
        && typeof message.text === 'string')
      .slice(-HISTORY_LIMIT)
  } catch {
    return []
  }
}

function writeHistory(messages) {
  try {
    const saved = messages
      .slice(-HISTORY_LIMIT)
      .map((message) => ({
        role: message.role,
        text: message.text.slice(0, MESSAGE_LIMIT),
      }))

    if (!saved.length) {
      window.localStorage.removeItem(HISTORY_KEY)
      return
    }

    window.localStorage.setItem(HISTORY_KEY, JSON.stringify(saved))
  } catch {
    // localStorage может быть недоступен или переполнен
  }
}

export default function AssistantPage() {
  const [checked, setChecked] = useState(false)
  const [authenticated, setAuthenticated] = useState(false)
  const [password, setPassword] = useState('')
  const [question, setQuestion] = useState('')
  const [messages, setMessages] = useState(readHistory)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    let active = true

    api
      .get('/assistant/status')
      .then((data) => {
        if (active) {
          setAuthenticated(Boolean(data?.authenticated))
        }
      })
      .catch(() => {
        if (active) {
          setAuthenticated(false)
        }
      })
      .finally(() => {
        if (active) {
          setChecked(true)
        }
      })

    return () => {
      active = false
    }
  }, [])

  useEffect(() => {
    writeHistory(messages)
  }, [messages])

  async function login(event) {
    event.preventDefault()
    setBusy(true)
    setError('')
    try {
      await api.post('/assistant/login', { password })
      setPassword('')
      setAuthenticated(true)
    } catch (e) {
      setError(e.message)
    } finally {
      setBusy(false)
    }
  }

  async function ask(event) {
    event.preventDefault()
    const text = question.trim()
    if (!text || busy) {
      return
    }

    setMessages((current) => [...current, { role: 'user', text }])
    setQuestion('')
    setBusy(true)
    setError('')

    try {
      const data = await api.post('/assistant/ask', { question: text })
      setMessages((current) => [...current, { role: 'assistant', text: data.answer }])
    } catch (e) {
      if (e.status === 401) {
        setAuthenticated(false)
        setError('Сессия истекла, войдите заново')
      } else {
        setError(e.message)
      }
    } finally {
      setBusy(false)
    }
  }

  async function logout() {
    try {
      await api.post('/assistant/logout', {})
    } catch {
      // даже если сессия уже истекла, локально выходим
    }
    setAuthenticated(false)
    setMessages([])
    setError('')
  }

  return (
    <section className="page">
      <header className="page-head">
        <div>
          <p className="eyebrow">Assistant</p>
          <h2>AI-помощник</h2>
        </div>
        <span className="badge">beta</span>
      </header>

      {!checked && <div className="card assistant-lock"><p className="empty">Проверяю доступ…</p></div>}

      {checked && !authenticated && (
        <form className="card form assistant-lock" onSubmit={login}>
          <h3>Доступ к AI</h3>
          <p className="assistant-note">
            Введите пароль, заданный в <code>AI_ACCESS_PASSWORD</code>. Ключ DeepSeek на сервере,
            в браузер он не попадает.
          </p>
          <label className="field">
            <span>Пароль</span>
            <input
              type="password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              autoFocus
              required
            />
          </label>
          {error && <p className="error">{error}</p>}
          <button className="primary" disabled={busy}>
            {busy ? 'Проверяю…' : 'Войти'}
          </button>
        </form>
      )}

      {checked && authenticated && (
        <div className="card chat-card">
          <div className="chat-head">
            <div>
              <strong>AI-помощник</strong>
              <p className="meta">Отвечает по API и проекту Roomly · история хранится локально</p>
            </div>
            <button type="button" className="ghost" onClick={logout}>
              Выйти
            </button>
          </div>

          <div className="chat-log">
            {!messages.length && (
              <div className="chat-empty">
                <p>Спросите про эндпоинты, брони или запуск проекта.</p>
                <div className="chat-suggestions">
                  {SUGGESTIONS.map((suggestion) => (
                    <button
                      key={suggestion}
                      type="button"
                      className="ghost"
                      onClick={() => setQuestion(suggestion)}
                    >
                      {suggestion}
                    </button>
                  ))}
                </div>
              </div>
            )}

            {messages.map((message, index) => (
              <div className={`chat-message ${message.role}`} key={index}>
                <span className="chat-role">{message.role === 'user' ? 'Вы' : 'AI'}</span>
                {message.role === 'user' ? (
                  <p className="chat-text">{message.text}</p>
                ) : (
                  <div className="markdown">
                    <Markdown remarkPlugins={[remarkGfm]}>{message.text}</Markdown>
                  </div>
                )}
              </div>
            ))}

            {busy && (
              <div className="chat-message assistant">
                <span className="chat-role">AI</span>
                <p>Думаю…</p>
              </div>
            )}
          </div>

          {error && <p className="error chat-error">{error}</p>}

          <form className="chat-form" onSubmit={ask}>
            <input
              value={question}
              onChange={(event) => setQuestion(event.target.value)}
              placeholder="Например: как создать бронь?"
              disabled={busy}
            />
            <button className="primary chat-send" disabled={busy || !question.trim()}>
              Спросить
            </button>
          </form>
        </div>
      )}
    </section>
  )
}
