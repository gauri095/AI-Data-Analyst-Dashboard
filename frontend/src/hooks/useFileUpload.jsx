// FIX: was completely empty
import { useState } from 'react';
import { uploadCSV } from '../services/api';

export function useFileUpload() {
  const [uploadedFile, setUploadedFile] = useState(null);
  const [loading,      setLoading]      = useState(false);
  const [error,        setError]        = useState(null);
  const [progress,     setProgress]     = useState(0);

  const upload = async (file) => {
    if (!file) return;
    setLoading(true);
    setError(null);
    setProgress(10);
    try {
      const data = await uploadCSV(file);
      setUploadedFile(data);
      setProgress(100);
      setTimeout(() => setProgress(0), 800);
      return data;
    } catch (err) {
      setError(err.message || 'Upload failed');
      setProgress(0);
    } finally {
      setLoading(false);
    }
  };

  const reset = () => {
    setUploadedFile(null);
    setError(null);
    setProgress(0);
  };

  return { uploadedFile, loading, error, progress, upload, reset };
}
