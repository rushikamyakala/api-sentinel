import { Outlet, useLocation } from 'react-router-dom'
import Sidebar from './Sidebar'
import Header from './Header'

const titles: Record<string, string> = {
  '/dashboard': 'Dashboard',
  '/apis': 'API Management',
  '/alerts': 'Alerts',
  '/notifications': 'Notifications',
}

export default function Layout() {
  const { pathname } = useLocation()
  const title = Object.entries(titles).find(([k]) => pathname.startsWith(k))?.[1] || 'API Sentinel'
  return (
    <div className="flex min-h-screen bg-gray-950">
      <Sidebar />
      <div className="flex-1 flex flex-col">
        <Header title={title} />
        <main className="flex-1 p-6 overflow-auto">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
