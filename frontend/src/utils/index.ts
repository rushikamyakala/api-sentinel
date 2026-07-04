export function statusBadgeClass(status: string) {
  switch (status) {
    case 'HEALTHY': return 'badge-healthy'
    case 'DOWN': return 'badge-down'
    case 'DEGRADED': return 'badge-degraded'
    case 'PAUSED': return 'badge-paused'
    default: return 'badge-unknown'
  }
}
export function statusDot(status: string) {
  switch (status) {
    case 'HEALTHY': return 'bg-green-500'
    case 'DOWN': return 'bg-red-500'
    case 'DEGRADED': return 'bg-yellow-500'
    default: return 'bg-gray-500'
  }
}
export function severityColor(severity: string) {
  switch (severity) {
    case 'CRITICAL': return 'text-red-400'
    case 'HIGH': return 'text-orange-400'
    case 'MEDIUM': return 'text-yellow-400'
    default: return 'text-blue-400'
  }
}
export function formatMs(ms?: number) {
  if (!ms) return '—'
  if (ms < 1000) return `${ms}ms`
  return `${(ms/1000).toFixed(2)}s`
}
export function formatUptime(pct: number) {
  return `${pct.toFixed(2)}%`
}
