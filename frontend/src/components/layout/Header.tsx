import { useEffect, useState } from 'react'
import { notificationsApi } from '../../api/notifications'

export default function Header({ title }: { title: string }) {
  const [unread, setUnread] = useState(0)
  useEffect(() => {
    notificationsApi.getUnreadCount().then(r => setUnread(r.data.data)).catch(() => {})
    const t = setInterval(() => {
      notificationsApi.getUnreadCount().then(r => setUnread(r.data.data)).catch(() => {})
    }, 30000)
    return () => clearInterval(t)
  }, [])
  return (
    <header className="h-16 bg-gray-900 border-b border-gray-800 flex items-center justify-between px-6">
      <h2 className="text-lg font-semibold text-white">{title}</h2>
      <div className="flex items-center gap-4">
        <div className="relative">
          <span className="text-xl">🔔</span>
          {unread > 0 && (
            <span className="absolute -top-1 -right-1 w-4 h-4 bg-red-500 text-white text-xs rounded-full flex items-center justify-center">
              {unread > 9 ? '9+' : unread}
            </span>
          )}
        </div>
        <div className="w-2 h-2 rounded-full bg-green-500 animate-pulse" title="Monitoring active" />
      </div>
    </header>
  )
}
