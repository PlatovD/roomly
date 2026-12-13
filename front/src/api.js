const BASE = import.meta.env.VITE_API_BASE || '/api/v1'

async function request(path, options = {}) {
  const response = await fetch(`${BASE}${path}`, options)

  if (response.status === 204) {
    return null
  }

  let body
  try {
    body = await response.json()
  } catch {
    const error = new Error(`HTTP ${response.status}`)
    error.status = response.status
    throw error
  }

  if (!response.ok || body.success === false) {
    const error = new Error(body?.error?.message || `HTTP ${response.status}`)
    error.status = response.status
    throw error
  }

  return body.data
}

function jsonRequest(method, path, body) {
  return request(path, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  })
}

export const api = {
  get: (path) => request(path),
  post: (path, body) => jsonRequest('POST', path, body),
  put: (path, body) => jsonRequest('PUT', path, body),
  delete: (path) => request(path, { method: 'DELETE' }),
}
