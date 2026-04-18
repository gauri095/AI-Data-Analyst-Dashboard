// FIX: was completely empty
export const CHART_COLORS = [
  '#3b82f6', '#10b981', '#f59e0b', '#ef4444',
  '#8b5cf6', '#06b6d4', '#f97316', '#84cc16',
];

/**
 * Convert backend {labels, data} format to Recharts [{name, value}] format
 */
export function toRechartsData(labels = [], data = []) {
  return labels.map((label, i) => ({
    name:  label,
    value: data[i] ?? 0,
  }));
}

/**
 * Pick the best chart type based on data size and operation
 */
export function suggestChartType(type, dataLength) {
  if (type === 'number') return 'number';
  if (type === 'pie' || dataLength <= 5) return 'pie';
  if (type === 'line') return 'line';
  return 'bar';
}

/**
 * Format a numeric value with optional unit prefix
 */
export function formatValue(value, unit = '') {
  if (value === null || value === undefined) return 'N/A';
  const num = Number(value);
  if (isNaN(num)) return String(value);
  return `${unit}${num.toLocaleString(undefined, { maximumFractionDigits: 2 })}`;
}
