import { Bar } from 'react-chartjs-2'
import { Chart as ChartJS, CategoryScale, LinearScale, BarElement, Tooltip } from 'chart.js'
import type { TimePoint } from '../../types'
import { format } from 'date-fns'

ChartJS.register(CategoryScale, LinearScale, BarElement, Tooltip)

export default function AvailabilityChart({ data }: { data: TimePoint[] }) {
  const sampled = data.filter((_, i) => i % Math.ceil(data.length / 60) === 0).slice(-60)
  const chartData = {
    labels: sampled.map(p => format(new Date(p.timestamp), 'HH:mm')),
    datasets: [{
      label: 'Availability',
      data: sampled.map(p => p.value * 100),
      backgroundColor: sampled.map(p => p.value === 1 ? 'rgba(34,197,94,0.7)' : 'rgba(239,68,68,0.7)'),
      borderRadius: 2,
    }]
  }
  const options = {
    responsive: true,
    plugins: { legend: { display: false } },
    scales: {
      x: { ticks: { color: '#9ca3af', font: { size: 10 } }, grid: { color: '#1f2937' } },
      y: { min: 0, max: 100, ticks: { color: '#9ca3af', font: { size: 10 } }, grid: { color: '#1f2937' } }
    }
  }
  if (!sampled.length) return <p className="text-gray-500 text-sm">No data available</p>
  return <Bar data={chartData} options={options} />
}
