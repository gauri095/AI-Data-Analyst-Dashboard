// FIX: was completely empty
export default function SummaryCard({ summary }) {
  if (!summary) return null;

  return (
    <div className="bg-blue-50 border border-blue-100 rounded-xl p-5 flex gap-3">
      <span className="text-xl mt-0.5">AI</span>
      <div>
        <p className="text-xs font-semibold text-blue-600 uppercase tracking-wide mb-1">
          AI Insight
        </p>
        <p className="text-sm text-gray-700 leading-relaxed">{summary}</p>
      </div>
    </div>
  );
}
