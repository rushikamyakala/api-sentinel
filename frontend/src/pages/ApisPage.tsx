import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { apisApi } from '../api/apis'
import type { Api } from '../types'
import { statusBadgeClass, formatMs, formatUptime } from '../utils'
import toast from 'react-hot-toast'
import ApiFormModal from '../components/apis/ApiFormModal'
import { connectMonitoringSocket, disconnectMonitoringSocket } from '../api/socket'
import { reportsApi } from '../api/reports'

export default function ApisPage() {
  const [apis, setApis] = useState<Api[]>([])
  const [loading, setLoading] = useState(true)
  const [showModal, setShowModal] = useState(false)
  const [editApi, setEditApi] = useState<Api | null>(null)

  const load = async () => {
    try {
      const res = await apisApi.getAll(
  0,
  100,
  search,
  statusFilter,
  methodFilter
)
      setApis(res.data.data.content)
    } catch { toast.error('Failed to load APIs') }
    finally { setLoading(false) }
  }

  useEffect(() => {
  load()

  connectMonitoringSocket(() => {
    console.log("📡 API list updated")
    load()
  })

  return () => {
    disconnectMonitoringSocket()
  }
}, [])

const [search, setSearch] = useState('')
const [statusFilter, setStatusFilter] = useState('')
const [methodFilter, setMethodFilter] = useState('')

  const handleDelete = async (id: number, name: string) => {
    if (!confirm(`Delete "${name}"? This cannot be undone.`)) return
    try { await apisApi.delete(id); toast.success('API deleted'); load() }
    catch { toast.error('Failed to delete API') }
  }

  const handleTogglePause = async (api: Api) => {
    try {
      if (api.isMonitoringPaused) { await apisApi.resume(api.id); toast.success('Monitoring resumed') }
      else { await apisApi.pause(api.id); toast.success('Monitoring paused') }
      load()
    } catch { toast.error('Action failed') }
  }
const downloadPdf = async () => {

  const response = await reportsApi.exportPdf()

  const url = window.URL.createObjectURL(
    new Blob([response.data])
  )

  const link = document.createElement('a')

  link.href = url

  link.setAttribute('download', 'api-report.pdf')

  document.body.appendChild(link)

  link.click()

  link.remove()

}

const downloadCsv = async () => {

  const response = await reportsApi.exportCsv()

  const url = window.URL.createObjectURL(
    new Blob([response.data])
  )

  const link = document.createElement('a')

  link.href = url

  link.setAttribute('download', 'api-report.csv')

  document.body.appendChild(link)

  link.click()

  link.remove()

}
  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h2 className="text-2xl font-bold text-white">API Management</h2>
        <button
    onClick={downloadPdf}
    className="btn-secondary"
>
    📄 Export PDF
</button>
<button
    onClick={downloadCsv}
    className="btn-secondary"
>
    📊 Export CSV
</button>
        <button onClick={() => { setEditApi(null); setShowModal(true) }} className="btn-primary">
          + Add API
        </button>
      </div>
      <div className="card flex flex-wrap gap-4 items-center">

  <input
    type="text"
    placeholder="🔍 Search API..."
    value={search}
    onChange={(e) => setSearch(e.target.value)}
    className="input flex-1 min-w-[220px]"
  />

  <select
    value={statusFilter}
    onChange={(e) => setStatusFilter(e.target.value)}
    className="input w-44"
  >
    <option value="">All Status</option>
    <option value="HEALTHY">Healthy</option>
    <option value="DOWN">Down</option>
    <option value="PAUSED">Paused</option>
    <option value="UNKNOWN">Unknown</option>
  </select>

  <select
    value={methodFilter}
    onChange={(e) => setMethodFilter(e.target.value)}
    className="input w-44"
  >
    <option value="">All Methods</option>
    <option value="GET">GET</option>
    <option value="POST">POST</option>
    <option value="PUT">PUT</option>
    <option value="DELETE">DELETE</option>
  </select>

  <button
    onClick={load}
    className="btn-primary"
  >
    Search
  </button>

</div>

      {loading ? (
        <div className="text-gray-400 py-12 text-center">Loading...</div>
      ) : apis.length === 0 ? (
        <div className="card text-center py-16">
          <p className="text-4xl mb-4">🔌</p>
          <p className="text-gray-400 mb-4">No APIs registered yet</p>
          <button onClick={() => setShowModal(true)} className="btn-primary">Register your first API</button>
        </div>
      ) : (
        <div className="card p-0 overflow-hidden">
          <table className="w-full text-sm">
            <thead className="border-b border-gray-800">
              <tr className="text-gray-400 text-xs uppercase tracking-wider">
                <th className="text-left py-3 px-4">API Name</th>
                <th className="text-left py-3 px-4">Method</th>
                <th className="text-left py-3 px-4">Status</th>
                <th className="text-left py-3 px-4">Response</th>
                <th className="text-left py-3 px-4">Uptime</th>
                <th className="text-left py-3 px-4">Last Check</th>
                <th className="text-right py-3 px-4">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-800">
              {apis.map(api => (
                <tr key={api.id} className="hover:bg-gray-800/50 transition-colors">
                  <td className="py-3 px-4">
                    <Link to={`/apis/${api.id}`} className="font-medium text-white hover:text-primary-400">
                      {api.name}
                    </Link>
                    <p className="text-xs text-gray-500 truncate max-w-xs">{api.url}</p>
                  </td>
                  <td className="py-3 px-4">
                    <span className="text-xs bg-gray-800 text-gray-300 px-2 py-0.5 rounded font-mono">{api.method}</span>
                  </td>
                  <td className="py-3 px-4">
                    <span className={statusBadgeClass(api.lastStatus)}>{api.lastStatus}</span>
                  </td>
                  <td className="py-3 px-4 text-gray-300">{formatMs(api.lastResponseTime ?? undefined)}</td>
                  <td className="py-3 px-4">
                    <span className={api.uptimePercentage >= 99 ? 'text-green-400' : api.uptimePercentage >= 95 ? 'text-yellow-400' : 'text-red-400'}>
                      {formatUptime(api.uptimePercentage)}
                    </span>
                  </td>
                  <td className="py-3 px-4 text-gray-400 text-xs">
                    {api.lastCheckedAt ? new Date(api.lastCheckedAt).toLocaleTimeString() : '—'}
                  </td>
                  <td className="py-3 px-4">
                    <div className="flex items-center justify-end gap-2">
                      <button onClick={() => handleTogglePause(api)}
                        className="text-xs text-gray-400 hover:text-white px-2 py-1 rounded bg-gray-800 hover:bg-gray-700">
                        {api.isMonitoringPaused ? '▶ Resume' : '⏸ Pause'}
                      </button>
                      <button onClick={() => { setEditApi(api); setShowModal(true) }}
                        className="text-xs text-gray-400 hover:text-white px-2 py-1 rounded bg-gray-800 hover:bg-gray-700">✏️</button>
                      <button onClick={() => handleDelete(api.id, api.name)}
                        className="text-xs text-red-400 hover:text-red-300 px-2 py-1 rounded bg-gray-800 hover:bg-gray-700">🗑️</button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {showModal && (
        <ApiFormModal
          api={editApi}
          onClose={() => setShowModal(false)}
          onSaved={() => { setShowModal(false); load() }}
        />
      )}
    </div>
  )
}
