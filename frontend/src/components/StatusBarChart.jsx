import { Bar, BarChart, CartesianGrid, Cell, LabelList, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { STATUS_LABELS } from './StatusBadge'
import { useTheme } from '../context/ThemeContext'

const STATUS_COLORS = {
  NEW: '#2a78d6',
  AUTO_RESOLVED: '#1baf7a',
  ESCALATED: '#eda100',
  IN_PROGRESS: '#008300',
  WAITING_ON_CUSTOMER: '#4a3aa7',
  RESOLVED: '#e34948',
  CLOSED: '#e87ba4',
  REOPENED: '#eb6834',
}

export default function StatusBarChart({ data, onStatusClick }) {
  const { theme } = useTheme()
  const isDark = theme === 'dark'
  const gridColor = isDark ? '#374151' : '#e1e0d9'
  const axisLineColor = isDark ? '#4b5563' : '#c3c2b7'
  const primaryTickColor = isDark ? '#d1d5db' : '#52514e'
  const secondaryTickColor = isDark ? '#9ca3af' : '#898781'

  const chartData = data.map((entry) => ({
    status: entry.status,
    label: STATUS_LABELS[entry.status] ?? entry.status,
    count: entry.count,
  }))

  return (
    <ResponsiveContainer width="100%" height={320}>
      <BarChart data={chartData} margin={{ top: 16, right: 16, left: 0, bottom: 48 }}>
        <CartesianGrid stroke={gridColor} vertical={false} />
        <XAxis
          dataKey="label"
          tick={{ fontSize: 12, fill: primaryTickColor }}
          angle={-35}
          textAnchor="end"
          interval={0}
          axisLine={{ stroke: axisLineColor }}
          tickLine={false}
        />
        <YAxis
          allowDecimals={false}
          tick={{ fontSize: 12, fill: secondaryTickColor }}
          axisLine={false}
          tickLine={false}
        />
        <Tooltip
          formatter={(value) => [value, 'Tickets']}
          labelFormatter={(label) => label}
          contentStyle={{
            fontSize: 13,
            borderRadius: 4,
            borderColor: gridColor,
            backgroundColor: isDark ? '#1f2937' : '#ffffff',
            color: isDark ? '#f3f4f6' : '#111827',
          }}
        />
        <Bar
          dataKey="count"
          radius={[4, 4, 0, 0]}
          cursor={onStatusClick ? 'pointer' : undefined}
          onClick={(entry) => onStatusClick?.(entry.status)}
        >
          {chartData.map((entry) => (
            <Cell key={entry.status} fill={STATUS_COLORS[entry.status] ?? secondaryTickColor} />
          ))}
          <LabelList dataKey="count" position="top" style={{ fontSize: 12, fill: primaryTickColor }} />
        </Bar>
      </BarChart>
    </ResponsiveContainer>
  )
}
