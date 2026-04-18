import { useState } from 'react';

const SUGGESTIONS = [
  'What are total sales by region?',
  'Show average order value by category',
  'Count records by status',
  'What is the maximum revenue?',
  'Top 5 products by quantity',
];

export default function QueryInput({ onQuery, loading }) {
  const [query, setQuery] = useState('');

  const handleSubmit = () => {
    const q = query.trim();
    if (!q || loading) return;
    onQuery(q);
    setQuery('');
  };

  return (
    <div className="bg-white rounded-xl border border-gray-200 p-5">
      <p className="text-sm font-medium text-gray-600 mb-3">Ask a question about your data</p>

      <div className="flex gap-2 mb-3">
        <input
          type="text"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          onKeyDown={(e) => e.key === 'Enter' && handleSubmit()}
          placeholder="e.g. What are total sales by region?"
          disabled={loading}
          className="flex-1 px-4 py-2.5 border border-gray-200 rounded-lg text-sm
                     focus:outline-none focus:border-blue-400 disabled:opacity-50"
        />
        <button
          onClick={handleSubmit}
          disabled={loading || !query.trim()}
          className="px-5 py-2.5 bg-blue-600 text-white rounded-lg text-sm font-medium
                     hover:bg-blue-700 disabled:opacity-40 disabled:cursor-not-allowed
                     transition-colors"
        >
          {loading ? 'Thinking...' : 'Ask'}
        </button>
      </div>

      {/* Suggestion pills */}
      <div className="flex flex-wrap gap-2">
        {SUGGESTIONS.map((s, i) => (
          <button
            key={i}
            onClick={() => onQuery(s)}
            disabled={loading}
            className="text-xs px-3 py-1 rounded-full border border-gray-200 text-gray-500
                       hover:bg-gray-50 hover:text-gray-700 disabled:opacity-40 transition-colors"
          >
            {s}
          </button>
        ))}
      </div>
    </div>
  );
}
