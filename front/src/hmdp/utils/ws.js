let ws = null
let reconnectTimer = null
const RECONNECT_INTERVAL = 5000

const listeners = {
  onConnected: null,
  onDisconnected: null,
  onMessage: null
}

export function initWs(userId, callbacks = {}) {
  if (ws) return
  listeners.onConnected = callbacks.onConnected
  listeners.onDisconnected = callbacks.onDisconnected
  listeners.onMessage = callbacks.onMessage
  connect(userId)
}

function connect(userId) {
  try {
    const protocol = location.protocol === 'https:' ? 'wss:' : 'ws:'
    const host = location.host
    ws = new WebSocket(`${protocol}//${host}/ws/${userId}`)

    ws.onopen = () => {
      if (reconnectTimer) {
        clearTimeout(reconnectTimer)
        reconnectTimer = null
      }
      listeners.onConnected && listeners.onConnected()
    }

    ws.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        listeners.onMessage && listeners.onMessage(data)
      } catch {
        listeners.onMessage && listeners.onMessage(event.data)
      }
    }

    ws.onclose = () => {
      listeners.onDisconnected && listeners.onDisconnected()
      scheduleReconnect(userId)
    }

    ws.onerror = () => {
      ws.close()
    }
  } catch {
    scheduleReconnect(userId)
  }
}

function scheduleReconnect(userId) {
  if (reconnectTimer) return
  reconnectTimer = setTimeout(() => {
    ws = null
    reconnectTimer = null
    connect(userId)
  }, RECONNECT_INTERVAL)
}

export function destroyWs() {
  if (reconnectTimer) {
    clearTimeout(reconnectTimer)
    reconnectTimer = null
  }
  if (ws) {
    ws.close()
    ws = null
  }
  listeners.onConnected = null
  listeners.onDisconnected = null
  listeners.onMessage = null
}

export function sendWsMessage(data) {
  if (ws && ws.readyState === WebSocket.OPEN) {
    ws.send(typeof data === 'string' ? data : JSON.stringify(data))
  }
}
