export function formatPrice(value) {
  const num = Number(value)
  return Number.isNaN(num) ? '0.00' : num.toFixed(2)
}

export function discountPercent(event) {
  const orig = Number(event?.originalPrice)
  const drop = Number(event?.dropPrice)
  if (!orig || orig <= drop) return 0
  return Math.round(((orig - drop) / orig) * 100)
}

export function formatEventDate(isoString) {
  if (!isoString) return ''
  const date = new Date(isoString)
  if (Number.isNaN(date.getTime())) return isoString.replace('T', ' ').slice(0, 16)
  return date.toLocaleString('en-US', {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

export function claimedPercent(event) {
  if (!event?.totalStock || event.totalStock <= 0) return 0
  const sold = Math.max(0, event.totalStock - (event.availableStock ?? 0))
  return Math.max(0, Math.min(100, Math.round((sold / event.totalStock) * 100)))
}

export function dealButtonLabel(event) {
  if (!event || event.status !== 1) return 'Coming Soon'
  if (event.availableStock <= 0) return 'Sold Out'
  return 'Buy Now'
}
