import { useEffect, useState } from 'react'
import { notificationsApi } from '../api/notifications'
import type { Notification } from '../types'
import toast from 'react-hot-toast'
import { formatDistanceToNow } from 'date-fns'
import { connectMonitoringSocket, disconnectMonitoringSocket } from '../api/socket'

const typeIcons: Record<string,string> = {
  API_DOWN: '🔴', API_RECOVERED: '✅', HIGH_LATENCY: '⚡', TIMEOUT: '⏱️', DEFAULT: '🔔'
}

export default function NotificationsPage() {
  const [notifications, setNotifications] = useState<Notification[]>([])
  const [loading, setLoading] = useState(true)

  const load = async () => {
    try { const r = await notificationsApi.getAll(); setNotifications(r.data.data.content) }
    catch { toast.error('Failed to load notifications') }
    finally { setLoading(false) }
  }

  const markAllRead = async () => {
    try { await notificationsApi.markAllRead(); toast.success('All marked as read'); load() }
    catch { toast.error('Failed to mark as read') }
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

  const unread = notifications.filter(n => !n.isRead).length

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold text-white">Notifications</h2>
          {unread > 0 && <p className="text-sm text-gray-400">{unread} unread</p>}
        </div>
        {unread > 0 && (
          <button onClick={markAllRead} className="btn-secondary text-sm">✓ Mark all read</button>
        )}
      </div>

      {loading ? <div className="text-gray-400 text-center py-12">Loading...</div>
        : notifications.length === 0 ? (
          <div className="card text-center py-16">
            <p className="text-4xl mb-4">📬</p>
            <p className="text-gray-400">No notifications yet</p>
          </div>
        ) : (
          <div className="space-y-2">
            {notifications.map(n => (
              <div key={n.id} className={`card flex items-start gap-3 ${!n.isRead ? 'border-primary-700' : ''}`}>
                <span className="text-xl mt-0.5">{typeIcons[n.type] || typeIcons.DEFAULT}</span>
                <div className="flex-1 min-w-0">
                  <p className={`text-sm font-medium ${n.isRead ? 'text-gray-300' : 'text-white'}`}>{n.title}</p>
                  {n.message && <p className="text-xs text-gray-400 mt-0.5">{n.message}</p>}
                  <p className="text-xs text-gray-500 mt-1">
                    {formatDistanceToNow(new Date(n.createdAt), { addSuffix: true })}
                  </p>
                </div>
                {!n.isRead && <span className="w-2 h-2 rounded-full bg-primary-500 mt-2 shrink-0" />}
              </div>
            ))}
          </div>
        )}
    </div>
  )
}
