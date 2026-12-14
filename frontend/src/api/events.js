const EVENTS_API_URL = 'http://localhost:8080/api/v1/events'

export async function getDropEvents() {
  const response = await fetch(EVENTS_API_URL)
  if (!response.ok) {
    throw new Error('Failed to load events')
  }
  return response.json()
}

export async function createDropEvent(payload) {
  const response = await fetch(EVENTS_API_URL, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(payload)
  })

  const data = await response.json()
  if (!response.ok) {
    throw new Error(data.detail || 'Failed to publish event')
  }
  return data
}
