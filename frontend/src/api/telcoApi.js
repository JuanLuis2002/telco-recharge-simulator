const API_BASE = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '')

export class ApiError extends Error {
  constructor(message, status) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: {
      Accept: 'application/json',
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...options.headers,
    },
    ...options,
  })

  const text = await response.text()
  let data = null
  if (text) {
    try {
      data = JSON.parse(text)
    } catch {
      data = text
    }
  }

  if (!response.ok) {
    const message = data?.message || data?.error || `Error HTTP ${response.status}`
    throw new ApiError(message, response.status)
  }

  return data
}

export function getCustomerById(customerId) {
  return request(`/api/customers/${encodeURIComponent(customerId)}`)
}

export function getCustomerByDocument(documentNumber) {
  const query = new URLSearchParams({ documentNumber })
  return request(`/api/customers?${query}`)
}

export function getCustomerByMsisdn(msisdn) {
  const query = new URLSearchParams({ msisdn })
  return request(`/api/customers?${query}`)
}

export function rechargeLine(msisdn, rechargeType, amountInput) {
  return request(`/api/lines/${encodeURIComponent(msisdn)}/recharges`, {
    method: 'POST',
    body: JSON.stringify({ rechargeType, amountInput: Number(amountInput) }),
  })
}

export function simulateUsage(msisdn, transactionType, quantity) {
  return request(`/api/lines/${encodeURIComponent(msisdn)}/transactions/simulate`, {
    method: 'POST',
    body: JSON.stringify({ transactionType, quantity: Number(quantity) }),
  })
}

export function getTariffs() {
  return request('/api/tariffs')
}
