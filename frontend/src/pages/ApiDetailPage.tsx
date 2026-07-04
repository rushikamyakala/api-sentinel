import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { apisApi } from '../api/apis'
import { analyticsApi } from '../api/analytics'
import { historyApi } from '../api/history'
import type { Api, Analytics, ResponseHistory } from '../types'
import { statusBadgeClass, formatMs, formatUptime } from '../utils'
import toast from 'react-hot-toast'
import ResponseTimeChart from '../components/analytics/ResponseTimeChart'
import AvailabilityChart from '../components/analytics/AvailabilityChart'

export default function ApiDetailPage() {
  const { id } = useParams<{ id: string }>()
  const [api, setApi] = useState<Api | null>(null)
  const [analytics, setAnalytics] = useState<Analytics | null>(null)
  const [history, setHistory] = useState<ResponseHistory[]>([])

  useEffect(() => {
    if (!id) return
    const apiId = parseInt(id)
    apisApi.getById(apiId).then(r => setApi(r.data.data)).catch(() => toast.error('Failed to load API'))
    analyticsApi.getByApiId(apiId).then(r => setAnalytics(r.data.data)).catch(() => {})
    historyApi.getByApiId(apiId, 0, 50).then(r => setHistory(r.data.data.content)).catch(() => {})
  }, [id])

  if (!api) return <div className="text-gray-400 text-center py-16">Loading...</div>

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-4">
        <Link to="/apis" className="text-gray-400 hover:text-white">← Back</Link>
        <span className="text-gray-600">/</span>
        <h2 className="text-xl font-bold text-white">{api.name}</h2>
        <span className={statusBadgeClass(api.lastStatus)}>{api.lastStatus}</span>
      </div>

      {/* API Info */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        {[
          { label: 'Response Time', value: formatMs(api.lastResponseTime ?? undefined) },
          { label: 'Uptime (24h)', value: formatUptime(api.uptimePercentage) },
          { label: 'Method', value: api.method },
          { label: 'Interval', value: `${api.checkIntervalMs / 1000}s` },
        ].map(stat => (
          <div key={stat.label} className="card">
            <p className="text-xs text-gray-400">{stat.label}</p>
            <p className="text-xl font-bold text-white mt-1">{stat.value}</p>
          </div>
        ))}
      </div>

      {/* Charts */}
      {analytics && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div className="card">
            <h3 className="text-sm font-semibold text-white mb-4">Response Time (7d)</h3>
            <ResponseTimeChart data={analytics.responseTimeSeries} />
          </div>
          <div className="card">
            <h3 className="text-sm font-semibold text-white mb-4">Availability (7d)</h3>
            <AvailabilityChart data={analytics.availabilitySeries} />
          </div>
        </div>
      )}

      {/* Analytics stats */}
      {analytics && (
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          {[
            { label: 'Daily Uptime', value: `${analytics.dailyUptime.toFixed(2)}%` },
            { label: 'Weekly Uptime', value: `${analytics.weeklyUptime.toFixed(2)}%` },
            { label: 'Monthly Uptime', value: `${analytics.monthlyUptime.toFixed(2)}%` },
            { label: 'Downtime (7d)', value: `${analytics.totalDowntimeMinutes}min` },
            { label: 'Avg Response', value: formatMs(analytics.avgResponseTime) },
            { label: 'Min Response', value: formatMs(analytics.minResponseTime) },
            { label: 'Max Response', value: formatMs(analytics.maxResponseTime) },
            { label: 'MTTR', value: `${analytics.meanTimeToRecovery.toFixed(0)}min` },
          ].map(s => (
            <div key={s.label} className="card">
              <p className="text-xs text-gray-400">{s.label}</p>
              <p className="text-lg font-bold text-white mt-1">{s.value}</p>
            </div>
          ))}
        </div>
      )}

      {/* Check History */}
      <div className="card">
        <h3 className="text-sm font-semibold text-white mb-4">Recent Checks</h3>
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-xs text-gray-400 uppercase border-b border-gray-800">
                <th className="text-left py-2 pr-4">Time</th>
                <th className="text-left py-2 pr-4">Status</th>
                <th className="text-left py-2 pr-4">Code</th>
                <th className="text-left py-2 pr-4">Response</th>
                <th className="text-left py-2">Error</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-800">
              {history.map(h => (
                <tr key={h.id}>
                  <td className="py-2 pr-4 text-gray-400 text-xs whitespace-nowrap">
                    {new Date(h.checkedAt).toLocaleString()}
                  </td>
                  <td className="py-2 pr-4">
                    <span className={h.isHealthy ? 'text-green-400' : 'text-red-400'}>
                      {h.isHealthy ? '✅ OK' : '❌ FAIL'}
                    </span>
                  </td>
                  <td className="py-2 pr-4 text-gray-300">{h.statusCode || '—'}</td>
                  <td className="py-2 pr-4 text-gray-300">{formatMs(h.responseTime ?? undefined)}</td>
                  <td className="py-2 text-red-400 text-xs">{h.errorMessage?.substring(0, 50) || '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}
