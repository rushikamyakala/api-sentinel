import { useEffect, useState } from 'react'
import { alertsApi } from '../api/alerts'
import type { Alert } from '../types'
import { severityColor } from '../utils'
import toast from 'react-hot-toast'
import { formatDistanceToNow } from 'date-fns'
import { connectMonitoringSocket, disconnectMonitoringSocket } from '../api/socket'

const statusColors: Record<string,string> = {
  OPEN: 'text-red-400 bg-red-900/30',
  ACKNOWLEDGED: 'text-yellow-400 bg-yellow-900/30',
  RESOLVED: 'text-green-400 bg-green-900/30',
}

export default function AlertsPage() {
  const [alerts, setAlerts] = useState<Alert[]>([])
  const [loading, setLoading] = useState(true)
  const [filter, setFilter] = useState<'ALL'|'OPEN'|'ACKNOWLEDGED'|'RESOLVED'>('ALL')

  const load = async () => {
    try { const r = await alertsApi.getAll(0, 100); setAlerts(r.data.data.content) }
    catch { toast.error('Failed to load alerts') }
    finally { setLoading(false) }
  }

  useEffect(() => {
  load()

  connectMonitoringSocket(() => {
    load()
  })

  return () => {
    disconnectMonitoringSocket()
  }
}, [])

  const ack = async (id: number) => {
    try { await alertsApi.acknowledge(id); toast.success('Alert acknowledged'); load() }
    catch { toast.error('Failed to acknowledge') }
  }
  const resolve = async (id: number) => {
    try { await alertsApi.resolve(id); toast.success('Alert resolved'); load() }
    catch { toast.error('Failed to resolve') }
  }

  const filtered = filter === 'ALL' ? alerts : alerts.filter(a => a.status === filter)

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h2 className="text-2xl font-bold text-white">Alerts</h2>
        <div className="flex gap-2">
          {(['ALL','OPEN','ACKNOWLEDGED','RESOLVED'] as const).map(s => (
            <button key={s} onClick={() => setFilter(s)}
              className={`text-xs px-3 py-1.5 rounded-lg font-medium transition-colors ${
                filter === s ? 'bg-primary-600 text-white' : 'bg-gray-800 text-gray-400 hover:text-white'}`}>
              {s}
            </button>
          ))}
        </div>
      </div>

      {loading ? <div className="text-gray-400 py-12 text-center">Loading...</div>
        : filtered.length === 0 ? (
          <div className="card text-center py-16">
            <p className="text-4xl mb-4">🎉</p>
            <p className="text-gray-400">No alerts found</p>
          </div>
        ) : (
          <div className="space-y-3">
            {filtered.map(alert => (
              <div key={alert.id} className="card flex items-start gap-4">
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2 mb-1">
                    <span className={`text-xs font-semibold px-2 py-0.5 rounded ${statusColors[alert.status]}`}>
                      {alert.status}
                    </span>
                    <span className={`text-xs font-medium ${severityColor(alert.severity)}`}>
                      {alert.severity}
                    </span>
                    <span className="text-xs text-gray-500">·</span>
                    <span className="text-xs text-gray-400">{alert.apiName}</span>
                  </div>
                  <p className="font-medium text-white">{alert.title}</p>
                  {alert.message && <p className="text-sm text-gray-400 mt-1 line-clamp-2">{alert.message}</p>}
                  <p className="text-xs text-gray-500 mt-2">
                    {formatDistanceToNow(new Date(alert.createdAt), { addSuffix: true })}
                    {alert.acknowledgedBy && ` · Ack by ${alert.acknowledgedBy}`}
                  </p>
                </div>
                <div className="flex gap-2 shrink-0">
                  {alert.status === 'OPEN' && (
                    <button onClick={() => ack(alert.id)} className="btn-secondary text-xs px-3 py-1">
                      Acknowledge
                    </button>
                  )}
                  {alert.status !== 'RESOLVED' && (
                    <button onClick={() => resolve(alert.id)} className="text-xs px-3 py-1 rounded-lg bg-green-900/40 text-green-400 hover:bg-green-900/60">
                      Resolve
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
    </div>
  )
}
