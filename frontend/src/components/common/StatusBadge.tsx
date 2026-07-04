import clsx from 'clsx'

const STATUS_MAP = {
  HEALTHY:  { cls: 'badge-healthy',  dot: 'bg-green-400',  label: 'Healthy'  },
  DOWN:     { cls: 'badge-down',     dot: 'bg-red-400',    label: 'Down'     },
  DEGRADED: { cls: 'badge-degraded', dot: 'bg-yellow-400', label: 'Degraded' },
  UNKNOWN:  { cls: 'badge-unknown',  dot: 'bg-gray-400',   label: 'Unknown'  },
  PAUSED:   { cls: 'badge-paused',   dot: 'bg-blue-400',   label: 'Paused'   },
}

export default function StatusBadge({ status }: { status: string }) {
  const cfg = STATUS_MAP[status as keyof typeof STATUS_MAP] || STATUS_MAP.UNKNOWN
  return (
    <span className={cfg.cls}>
      <span className={clsx('w-1.5 h-1.5 rounded-full animate-pulse-slow', cfg.dot)} />
      {cfg.label}
    </span>
  )
}
