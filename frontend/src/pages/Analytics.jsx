// FIX: was completely empty
import { useState } from 'react';
import { useAnalysis } from '../hooks/useAnalysis';
import QueryInput      from '../components/QueryInput';
import ChartDisplay    from '../components/ChartDisplay';
import SummaryCard     from '../components/SummaryCard';

export default function Analytics({ fileId }) {
  const { result, loading, error, history, query } = useAnalysis(fileId);
  const [activeTab, setActiveTab] = useState('chart');

  if (!fileId) {
    return (
      <div className="text-center text-gray-400 py-16 text-sm">
        Upload a CSV file first to start analysing.
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <QueryInput onQuery={query} loading={loading} />

      {error && (
        <div className="p-4 bg-red-50 border border-red-200 rounded-lg text-red-700 text-sm">
          {error}
        </div>
      )}

      {result && (
        <>
          <SummaryCard summary={result.summary} />

          {/* Tab switcher */}
          <div className="flex gap-2 border-b border-gray-200">
            {['chart', 'table'].map((tab) => (
              <button
                key={tab}
                onClick={() => setActiveTab(tab)}
                className={`px-4 py-2 text-sm font-medium border-b-2 transition-colors ${
                  activeTab === tab
                    ? 'border-blue-500 text-blue-600'
                    : 'border-transparent text-gray-500 hover:text-gray-700'
                }`}
              >
                {tab.charAt(0).toUpperCase() + tab.slice(1)}
              </button>
            ))}
          </div>

          {activeTab === 'chart' && <ChartDisplay chartData={result.chartData} />}

          {activeTab === 'table' && result.tableData?.length > 0 && (
            <div className="bg-white rounded-xl border border-gray-200 overflow-x-auto">
              <table className="w-full text-sm text-left">
                <thead className="border-b border-gray-100">
                  <tr>
                    {Object.keys(result.tableData[0]).map((col) => (
                      <th key={col} className="px-4 py-3 font-medium text-gray-600">
                        {col}
                      </th>
                    ))}
                  </tr>
                </thead>
                <tbody>
                  {result.tableData.map((row, i) => (
                    <tr key={i} className="border-b border-gray-50 hover:bg-gray-50">
                      {Object.values(row).map((val, j) => (
                        <td key={j} className="px-4 py-2.5 text-gray-700">
                          {typeof val === 'number' ? val.toLocaleString() : String(val)}
                        </td>
                      ))}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {/* Query history */}
          {history.length > 1 && (
            <div>
              <p className="text-xs font-medium text-gray-400 uppercase tracking-wide mb-2">
                Previous queries
              </p>
              <div className="space-y-1">
                {history.slice(1).map((h, i) => (
                  <button
                    key={i}
                    onClick={() => query(h.query)}
                    className="w-full text-left px-3 py-2 rounded-lg text-sm text-gray-600
                               hover:bg-gray-100 transition-colors"
                  >
                    {h.query}
                  </button>
                ))}
              </div>
            </div>
          )}
        </>
      )}
    </div>
  );
}
