interface Props { icon: string; label: string; value: string | number; color?: string }
export default function StatCard({ icon, label, value, color = 'text-white' }: Props) {
  return (
    <div className="card">
      <div className="flex items-center justify-between mb-2">
        <span className="text-2xl">{icon}</span>
      </div>
      <p className={`text-2xl font-bold ${color}`}>{value}</p>
      <p className="text-xs text-gray-400 mt-1">{label}</p>
    </div>
  )
}
