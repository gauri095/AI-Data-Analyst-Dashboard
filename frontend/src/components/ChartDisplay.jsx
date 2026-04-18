import {
  BarChart, Bar, PieChart, Pie, Cell, LineChart, Line,
  XAxis, YAxis, CartesianGrid, Tooltip, Legend,
  ResponsiveContainer,
} from 'recharts';

const COLORS = ['#3b82f6','#10b981','#f59e0b','#ef4444','#8b5cf6','#06b6d4','#f97316'];

export default function ChartDisplay({ chartData }) {
  // FIX: guard â€” chartData may be null if analysis result has no chart
  if (!chartData) return null;

  const { type, title, labels, data, value, unit = '' } = chartData;

  // â”€â”€ Number card â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
  if (type === 'number' || (!labels && value !== undefined)) {
    return (
      <div className="bg-white rounded-xl border border-gray-200 p-6 text-center">
        {title && <p className="text-sm text-gray-500 mb-1">{title}</p>}
        <p className="text-5xl font-bold text-blue-600">
          {unit}{typeof value === 'number' ? value.toLocaleString() : value}
        </p>
      </div>
    );
  }

  // â”€â”€ Build recharts-compatible data â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
  // FIX: Recharts needs [{name, value}] â€” backend sends separate labels/data arrays
  const chartPoints = (labels || []).map((label, i) => ({
    name: label,
    value: Array.isArray(data) ? (data[i] ?? 0) : 0,
  }));

  if (!chartPoints.length) {
    return (
      <div className="bg-white rounded-xl border border-gray-200 p-6 text-center text-gray-400 text-sm">
        No chart data available.
      </div>
    );
  }

  return (
    <div className="bg-white rounded-xl border border-gray-200 p-5">
      {title && <p className="text-sm font-medium text-gray-700 mb-4">{title}</p>}

      <ResponsiveContainer width="100%" height={300}>
        {type === 'pie' ? (
          <PieChart>
            <Pie data={chartPoints} dataKey="value" nameKey="name"
                 outerRadius={110} label={({ name, percent }) =>
                   `${name} ${(percent * 100).toFixed(0)}%`}>
              {chartPoints.map((_, i) => (
                <Cell key={i} fill={COLORS[i % COLORS.length]} />
              ))}
            </Pie>
            <Tooltip formatter={(v) => `${unit}${Number(v).toLocaleString()}`} />
            <Legend />
          </PieChart>
        ) : type === 'line' ? (
          <LineChart data={chartPoints}>
            <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
            <XAxis dataKey="name" tick={{ fontSize: 12 }} />
            <YAxis tick={{ fontSize: 12 }}
                   tickFormatter={(v) => `${unit}${Number(v).toLocaleString()}`} />
            <Tooltip formatter={(v) => `${unit}${Number(v).toLocaleString()}`} />
            <Line type="monotone" dataKey="value" stroke="#3b82f6"
                  strokeWidth={2} dot={{ r: 4 }} />
          </LineChart>
        ) : (
          // Default: bar
          <BarChart data={chartPoints}>
            <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
            <XAxis dataKey="name" tick={{ fontSize: 12 }} />
            <YAxis tick={{ fontSize: 12 }}
                   tickFormatter={(v) => `${unit}${Number(v).toLocaleString()}`} />
            <Tooltip formatter={(v) => `${unit}${Number(v).toLocaleString()}`} />
            <Bar dataKey="value" radius={[4, 4, 0, 0]}>
              {chartPoints.map((_, i) => (
                <Cell key={i} fill={COLORS[i % COLORS.length]} />
              ))}
            </Bar>
          </BarChart>
        )}
      </ResponsiveContainer>
    </div>
  );
}
