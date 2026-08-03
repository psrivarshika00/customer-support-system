import { Cell, Legend, Pie, PieChart, ResponsiveContainer, Tooltip } from 'recharts'
import { CATEGORY_LABELS } from './CategoryBadge'
import { useTheme } from '../context/ThemeContext'

const CATEGORY_COLORS = {
  BILLING: '#2a78d6',
  TECHNICAL: '#1baf7a',
  GENERAL: '#eda100',
  OTHER: '#008300',
}

export default function CategoryPieChart({ data, onCategoryClick }) {
  const { theme } = useTheme()
  const isDark = theme === 'dark'
  const gridColor = isDark ? '#374151' : '#e1e0d9'
  const axisLineColor = isDark ? '#4b5563' : '#c3c2b7'
  const secondaryTickColor = isDark ? '#9ca3af' : '#898781'

  const total = data.reduce((sum, entry) => sum + entry.count, 0)
  const chartData = data
    .filter((entry) => entry.count > 0)
    .map((entry) => ({
      category: entry.category,
      name: CATEGORY_LABELS[entry.category] ?? entry.category,
      value: entry.count,
    }))

  if (total === 0) {
    return <p className="text-gray-500 dark:text-gray-400 text-center py-12">No tickets yet.</p>
  }

  return (
    <ResponsiveContainer width="100%" height={320}>
      <PieChart>
        <Pie
          data={chartData}
          dataKey="value"
          nameKey="name"
          cx="50%"
          cy="50%"
          outerRadius={100}
          label={({ name, value }) => `${name} (${value})`}
          labelLine={{ stroke: axisLineColor }}
          cursor={onCategoryClick ? 'pointer' : undefined}
          onClick={(entry) => onCategoryClick?.(entry.category)}
        >
          {chartData.map((entry) => (
            <Cell key={entry.category} fill={CATEGORY_COLORS[entry.category] ?? secondaryTickColor} />
          ))}
        </Pie>
        <Tooltip
          formatter={(value) => [value, 'Tickets']}
          contentStyle={{
            fontSize: 13,
            borderRadius: 4,
            borderColor: gridColor,
            backgroundColor: isDark ? '#1f2937' : '#ffffff',
            color: isDark ? '#f3f4f6' : '#111827',
          }}
        />
        <Legend wrapperStyle={{ fontSize: 13, color: secondaryTickColor }} />
      </PieChart>
    </ResponsiveContainer>
  )
}
