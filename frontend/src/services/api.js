// FIX: api.js was completely empty â€” this is the file App.jsx imports from
// Using /api prefix which is proxied to http://localhost:8080/api by vite.config.js
const BASE_URL = '/api';

/**
 * Upload a CSV file
 * @param {File} file
 * @param {string} userId
 */
export const uploadCSV = async (file, userId = 'default-user') => {
  const formData = new FormData();
  formData.append('file', file);
  formData.append('userId', userId);

  // FIX: do NOT set Content-Type header manually with FormData â€”
  // browser must set it automatically to include the multipart boundary
  const res = await fetch(`${BASE_URL}/files/upload`, {
    method: 'POST',
    body: formData,
  });

  if (!res.ok) {
    const err = await res.json().catch(() => ({ message: 'Upload failed' }));
    throw new Error(err.message || `Upload failed: ${res.status}`);
  }

  return res.json();
};

/**
 * Send a natural language query
 * @param {string} query
 * @param {string} fileId
 * @param {string} userId
 */
export const sendQuery = async (query, fileId, userId = 'default-user') => {
  const res = await fetch(
    `${BASE_URL}/analysis/query?fileId=${fileId}&userId=${userId}`,
    {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ query, fileId }),
    }
  );

  if (!res.ok) {
    const err = await res.json().catch(() => ({ message: 'Query failed' }));
    throw new Error(err.message || `Query failed: ${res.status}`);
  }

  return res.json();
};

/**
 * Get metadata for an uploaded file
 */
export const getFileInfo = async (fileId, userId = 'default-user') => {
  const res = await fetch(`${BASE_URL}/files/${fileId}?userId=${userId}`);

  if (!res.ok) {
    const err = await res.json().catch(() => ({ message: 'Not found' }));
    throw new Error(err.message || `Fetch failed: ${res.status}`);
  }

  return res.json();
};

/**
 * List all files for a user
 */
export const listFiles = async (userId = 'default-user') => {
  const res = await fetch(`${BASE_URL}/files?userId=${userId}`);

  if (!res.ok) {
    const err = await res.json().catch(() => ({ message: 'List failed' }));
    throw new Error(err.message || `List failed: ${res.status}`);
  }

  return res.json();
};

/**
 * Delete a file
 */
export const deleteFile = async (fileId, userId = 'default-user') => {
  const res = await fetch(`${BASE_URL}/files/${fileId}?userId=${userId}`, {
    method: 'DELETE',
  });

  if (!res.ok) {
    const err = await res.json().catch(() => ({ message: 'Delete failed' }));
    throw new Error(err.message || `Delete failed: ${res.status}`);
  }

  return res.json();
};

/**
 * Check if backend is reachable
 */
export const checkHealth = async () => {
  try {
    const res = await fetch(`${BASE_URL}/files/health`);
    return res.ok;
  } catch {
    return false;
  }
};
