import type { Api } from '../../types'
import { statusBadgeClass, formatMs } from '../../utils'
import { Link } from 'react-router-dom'

export default function ApiStatusList({ apis, emptyMessage }: { apis: Api[]; emptyMessage: string }) {
  if (!apis?.length) return <p className="text-gray-500 text-sm">{emptyMessage}</p>
  return (
    <div className="space-y-2">
      {apis.map(api => (
        <Link key={api.id} to={`/apis/${api.id}`} className="flex items-center justify-between p-3 rounded-lg bg-gray-800 hover:bg-gray-750 transition-colors">
          <div className="min-w-0">
            <p className="text-sm font-medium text-white truncate">{api.name}</p>
            <p className="text-xs text-gray-400 truncate">{api.url}</p>
          </div>
          <div className="flex items-center gap-3 ml-4">
            <span className="text-xs text-gray-400">{formatMs(api.lastResponseTime ?? undefined)}</span>
            <span className={statusBadgeClass(api.lastStatus)}>{api.lastStatus}</span>
          </div>
        </Link>
      ))}
    </div>
  )
}
