import { Line } from 'react-chartjs-2'
import { Chart as ChartJS, CategoryScale, LinearScale, PointElement, LineElement, Tooltip, Filler } from 'chart.js'
import type { TimePoint } from '../../types'
import { format } from 'date-fns'

ChartJS.register(CategoryScale, LinearScale, PointElement, LineElement, Tooltip, Filler)

export default function ResponseTimeChart({ data }: { data: TimePoint[] }) {
  const sampled = data.filter((_, i) => i % Math.ceil(data.length / 60) === 0).slice(-60)
  const chartData = {
    labels: sampled.map(p => format(new Date(p.timestamp), 'HH:mm')),
    datasets: [{
      label: 'Response Time (ms)',
      data: sampled.map(p => p.value),
      borderColor: '#6366f1',
      backgroundColor: 'rgba(99,102,241,0.1)',
      fill: true,
      tension: 0.3,
      pointRadius: 0,
      borderWidth: 2,
    }]
  }
  const options = {
    responsive: true,
    plugins: { legend: { display: false }, tooltip: { mode: 'index' as const, intersect: false } },
    scales: {
      x: { ticks: { color: '#9ca3af', font: { size: 10 } }, grid: { color: '#1f2937' } },
      y: { ticks: { color: '#9ca3af', font: { size: 10 } }, grid: { color: '#1f2937' } }
    }
  }
  if (!sampled.length) return <p className="text-gray-500 text-sm">No data available</p>
  return <Line data={chartData} options={options} />
}
