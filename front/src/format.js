export const shortId = (id) => (id ? id.slice(0, 8) : '—')

export const formatDateTime = (value) => {
  if (!value) {
    return '—'
  }
  return new Date(value).toLocaleString('ru-RU', {
    day: '2-digit',
    month: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  })
}

export const toApiDateTime = (value) => {
  if (!value) {
    return ''
  }
  return value.length === 16 ? `${value}:00` : value
}

export const formatTime = (value) => {
  if (!value) {
    return '—'
  }
  return new Date(value).toLocaleTimeString('ru-RU', {
    hour: '2-digit',
    minute: '2-digit',
  })
}
