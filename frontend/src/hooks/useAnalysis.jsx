// FIX: was completely empty
import { useState } from 'react';
import { sendQuery } from '../services/api';

export function useAnalysis(fileId) {
  const [result,  setResult]  = useState(null);
  const [loading, setLoading] = useState(false);
  const [error,   setError]   = useState(null);
  const [history, setHistory] = useState([]);

  const query = async (queryText) => {
    if (!fileId || !queryText.trim()) return;
    setLoading(true);
    setError(null);
    try {
      const data = await sendQuery(queryText, fileId);
      setResult(data);
      setHistory((prev) => [{ query: queryText, result: data }, ...prev]);
      return data;
    } catch (err) {
      setError(err.message || 'Query failed');
    } finally {
      setLoading(false);
    }
  };

  const reset = () => {
    setResult(null);
    setError(null);
  };

  return { result, loading, error, history, query, reset };
}
