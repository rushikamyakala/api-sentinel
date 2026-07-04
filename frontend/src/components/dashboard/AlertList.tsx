import type { Alert } from '../../types'
import { severityColor } from '../../utils'
import { formatDistanceToNow } from 'date-fns'

export default function AlertList({ alerts }: { alerts: Alert[] }) {
  if (!alerts?.length) return <p className="text-gray-500 text-sm">No open alerts 🎉</p>
  return (
    <div className="space-y-2">
      {alerts.map(a => (
        <div key={a.id} className="flex items-start gap-3 p-3 rounded-lg bg-gray-800">
          <span className={`text-sm font-bold ${severityColor(a.severity)} mt-0.5`}>⚠</span>
          <div className="min-w-0 flex-1">
            <p className="text-sm font-medium text-white">{a.title}</p>
            <p className="text-xs text-gray-400">{a.apiName} · {formatDistanceToNow(new Date(a.createdAt), { addSuffix: true })}</p>
          </div>
          <span className={`text-xs ${severityColor(a.severity)}`}>{a.severity}</span>
        </div>
      ))}
    </div>
  )
}
