import { useEffect, useState } from 'react'
import { dashboardApi } from '../api/dashboard'
import type { Dashboard } from '../types'
import StatCard from '../components/dashboard/StatCard'
import ApiStatusList from '../components/dashboard/ApiStatusList'
import AlertList from '../components/dashboard/AlertList'
import toast from 'react-hot-toast'
import { formatMs } from '../utils'
import { connectMonitoringSocket, disconnectMonitoringSocket } from '../services/websocket'

export default function DashboardPage() {
  const [data, setData] = useState<Dashboard | null>(null)
  const [loading, setLoading] = useState(true)

  const load = async () => {
    try {
      const res = await dashboardApi.get()
      setData(res.data.data)
    } catch {
      toast.error('Failed to load dashboard')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
  load()

  connectMonitoringSocket(() => {
    console.log("📡 Live monitoring update received")
    load()
  })

  const t = setInterval(load, 30000)

  return () => {
    clearInterval(t)
    disconnectMonitoringSocket()
  }
}, [])

  if (loading) return (
    <div className="flex items-center justify-center h-64">
      <div className="text-gray-400 flex gap-2 items-center">
        <svg className="animate-spin h-5 w-5" fill="none" viewBox="0 0 24 24">
          <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"/>
          <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
        </svg>
        Loading dashboard...
      </div>
    </div>
  )
  if (!data) return null

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h2 className="text-2xl font-bold text-white">Overview</h2>
        <button onClick={load} className="btn-secondary text-sm">🔄 Refresh</button>
      </div>

      {/* Stat Cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard icon="🔌" label="Total APIs" value={data.totalApis} color="text-white" />
        <StatCard icon="✅" label="Healthy" value={data.healthyApis} color="text-green-400" />
        <StatCard icon="🔴" label="Down" value={data.failedApis} color="text-red-400" />
        <StatCard icon="⏸️" label="Paused" value={data.pausedApis} color="text-gray-400" />
      </div>

      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard icon="📈" label="Availability" value={`${data.availabilityPercentage.toFixed(2)}%`} color="text-primary-400" />
        <StatCard icon="⚡" label="Avg Response" value={formatMs(data.averageResponseTime)} color="text-blue-400" />
        <StatCard icon="🔔" label="Open Alerts" value={data.openAlerts} color="text-yellow-400" />
        <StatCard icon="❌" label="Today Failures" value={data.todayFailures} color="text-red-400" />
      </div>

      {/* Bottom section */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="card">
          <h3 className="text-base font-semibold text-white mb-4">🐌 Slowest APIs</h3>
          <ApiStatusList apis={data.topSlowApis} emptyMessage="No slow APIs detected" />
        </div>
        <div className="card">
          <h3 className="text-base font-semibold text-white mb-4">🔴 Failed APIs</h3>
          <ApiStatusList apis={data.topFailedApis} emptyMessage="No failed APIs 🎉" />
        </div>
      </div>

      <div className="card">
        <h3 className="text-base font-semibold text-white mb-4">🔔 Recent Alerts</h3>
        <AlertList alerts={data.recentAlerts} />
      </div>
    </div>
  )
}
