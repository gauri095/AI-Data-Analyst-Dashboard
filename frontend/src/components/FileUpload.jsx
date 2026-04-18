import { useState, useRef, useCallback } from 'react';
import { uploadCSV } from '../services/api';

export default function FileUpload({ onFileUploaded }) {
  const [file,      setFile]      = useState(null);
  const [loading,   setLoading]   = useState(false);
  const [error,     setError]     = useState(null);
  const [progress,  setProgress]  = useState(0);
  const [done,      setDone]      = useState(false);
  const [dragging,  setDragging]  = useState(false);
  const inputRef = useRef();

  const validate = (f) => {
    if (!f.name.toLowerCase().endsWith('.csv'))
      return 'Only .csv files are accepted';
    if (f.size > 10 * 1024 * 1024)
      return 'File must be under 10 MB';
    return null;
  };

  const pick = (f) => {
    const err = validate(f);
    if (err) { setError(err); return; }
    setFile(f);
    setError(null);
    setDone(false);
  };

  const handleChange  = (e) => pick(e.target.files[0]);
  const handleDrop    = useCallback((e) => {
    e.preventDefault(); setDragging(false);
    if (e.dataTransfer.files[0]) pick(e.dataTransfer.files[0]);
  }, []);
  const handleDragOver = (e) => { e.preventDefault(); setDragging(true); };
  const handleDragLeave = () => setDragging(false);

  const handleUpload = async () => {
    if (!file || loading) return;
    setLoading(true); setError(null); setProgress(0);
    const interval = setInterval(() =>
      setProgress(p => p < 85 ? p + Math.random() * 12 : p), 200);
    try {
      const data = await uploadCSV(file);
      clearInterval(interval);
      setProgress(100);
      setTimeout(() => { setDone(true); onFileUploaded(data); }, 400);
    } catch (err) {
      clearInterval(interval);
      setError(err.message || 'Upload failed');
      setProgress(0);
    } finally {
      setLoading(false);
    }
  };

  const reset = () => {
    setFile(null); setDone(false);
    setError(null); setProgress(0);
  };

  return (
    <>
      <style>{`
        @import url('https://fonts.googleapis.com/css2?family=Syne:wght@400;500;600;700;800&family=DM+Mono:wght@300;400;500&display=swap');

        .fu-root {
          font-family: 'Syne', sans-serif;
          --ink: #0f0f0f;
          --ink2: #555;
          --line: #e2e2e2;
          --accent: #2563eb;
          --accent-dim: #eff4ff;
          --green: #16a34a;
          --red: #dc2626;
          --radius: 16px;
          --mono: 'DM Mono', monospace;
        }

        .fu-card {
          background: #fff;
          border: 1.5px solid var(--line);
          border-radius: var(--radius);
          overflow: hidden;
        }

        .fu-header {
          padding: 28px 32px 20px;
          border-bottom: 1.5px solid var(--line);
          display: flex;
          align-items: center;
          justify-content: space-between;
        }

        .fu-header-left h2 {
          margin: 0 0 2px;
          font-size: 18px;
          font-weight: 700;
          color: var(--ink);
          letter-spacing: -0.3px;
        }

        .fu-header-left p {
          margin: 0;
          font-size: 12px;
          color: var(--ink2);
          font-family: var(--mono);
          font-weight: 300;
        }

        .fu-badge {
          font-family: var(--mono);
          font-size: 10px;
          font-weight: 500;
          color: var(--accent);
          background: var(--accent-dim);
          padding: 4px 10px;
          border-radius: 100px;
          letter-spacing: 0.5px;
        }

        .fu-body { padding: 28px 32px; }

        /* Drop zone */
        .fu-zone {
          border: 1.5px dashed var(--line);
          border-radius: 12px;
          padding: 40px 24px;
          text-align: center;
          cursor: pointer;
          transition: border-color 0.15s, background 0.15s;
          position: relative;
          background: #fafafa;
        }

        .fu-zone:hover, .fu-zone.drag {
          border-color: var(--accent);
          background: var(--accent-dim);
        }

        .fu-zone.has-file {
          border-style: solid;
          border-color: var(--accent);
          background: var(--accent-dim);
        }

        .fu-zone-icon {
          width: 48px;
          height: 48px;
          margin: 0 auto 14px;
          background: #fff;
          border: 1.5px solid var(--line);
          border-radius: 12px;
          display: flex;
          align-items: center;
          justify-content: center;
          transition: border-color 0.15s;
        }

        .fu-zone:hover .fu-zone-icon,
        .fu-zone.drag .fu-zone-icon,
        .fu-zone.has-file .fu-zone-icon {
          border-color: var(--accent);
        }

        .fu-zone-title {
          font-size: 14px;
          font-weight: 600;
          color: var(--ink);
          margin: 0 0 4px;
        }

        .fu-zone-sub {
          font-size: 12px;
          color: var(--ink2);
          margin: 0;
          font-family: var(--mono);
        }

        /* File pill */
        .fu-file-pill {
          display: flex;
          align-items: center;
          gap: 12px;
          background: #fff;
          border: 1.5px solid var(--line);
          border-radius: 10px;
          padding: 12px 16px;
          margin-top: 16px;
          animation: fu-slide-in 0.2s ease;
        }

        @keyframes fu-slide-in {
          from { opacity: 0; transform: translateY(-6px); }
          to   { opacity: 1; transform: translateY(0); }
        }

        .fu-file-icon {
          width: 36px;
          height: 36px;
          background: var(--accent-dim);
          border-radius: 8px;
          display: flex;
          align-items: center;
          justify-content: center;
          flex-shrink: 0;
        }

        .fu-file-name {
          font-size: 13px;
          font-weight: 600;
          color: var(--ink);
          margin: 0 0 2px;
          font-family: var(--mono);
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
          max-width: 220px;
        }

        .fu-file-meta {
          font-size: 11px;
          color: var(--ink2);
          margin: 0;
          font-family: var(--mono);
        }

        .fu-file-clear {
          margin-left: auto;
          width: 28px;
          height: 28px;
          border-radius: 6px;
          border: 1px solid var(--line);
          background: none;
          cursor: pointer;
          display: flex;
          align-items: center;
          justify-content: center;
          color: var(--ink2);
          flex-shrink: 0;
          transition: background 0.12s, color 0.12s;
        }

        .fu-file-clear:hover { background: #fee2e2; color: var(--red); border-color: #fca5a5; }

        /* Progress */
        .fu-progress-wrap {
          margin-top: 16px;
          animation: fu-slide-in 0.2s ease;
        }

        .fu-progress-row {
          display: flex;
          justify-content: space-between;
          font-size: 11px;
          color: var(--ink2);
          font-family: var(--mono);
          margin-bottom: 6px;
        }

        .fu-progress-track {
          height: 4px;
          background: var(--line);
          border-radius: 100px;
          overflow: hidden;
        }

        .fu-progress-bar {
          height: 100%;
          background: var(--accent);
          border-radius: 100px;
          transition: width 0.2s ease;
        }

        /* Error */
        .fu-error {
          display: flex;
          align-items: center;
          gap: 8px;
          margin-top: 14px;
          padding: 10px 14px;
          background: #fef2f2;
          border: 1px solid #fecaca;
          border-radius: 8px;
          font-size: 12px;
          color: var(--red);
          font-family: var(--mono);
          animation: fu-slide-in 0.2s ease;
        }

        /* Success */
        .fu-success {
          display: flex;
          align-items: center;
          gap: 10px;
          padding: 14px 16px;
          background: #f0fdf4;
          border: 1.5px solid #86efac;
          border-radius: 10px;
          margin-top: 16px;
          animation: fu-slide-in 0.25s ease;
        }

        .fu-success-icon {
          width: 32px;
          height: 32px;
          background: var(--green);
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          flex-shrink: 0;
        }

        .fu-success p { margin: 0; font-size: 13px; font-weight: 600; color: var(--green); }
        .fu-success span { font-size: 11px; color: #15803d; font-family: var(--mono); }

        /* Footer */
        .fu-footer {
          padding: 20px 32px 28px;
        }

        .fu-btn {
          width: 100%;
          padding: 13px;
          border-radius: 10px;
          border: none;
          font-family: 'Syne', sans-serif;
          font-size: 14px;
          font-weight: 700;
          letter-spacing: 0.2px;
          cursor: pointer;
          transition: opacity 0.15s, transform 0.1s;
          display: flex;
          align-items: center;
          justify-content: center;
          gap: 8px;
        }

        .fu-btn-primary {
          background: var(--ink);
          color: #fff;
        }

        .fu-btn-primary:hover:not(:disabled) { opacity: 0.85; }
        .fu-btn-primary:active:not(:disabled) { transform: scale(0.99); }
        .fu-btn-primary:disabled { opacity: 0.35; cursor: not-allowed; }

        .fu-btn-ghost {
          background: none;
          border: 1.5px solid var(--line);
          color: var(--ink);
          margin-top: 10px;
        }
        .fu-btn-ghost:hover { background: #f5f5f5; }

        .fu-spinner {
          width: 16px; height: 16px;
          border: 2px solid rgba(255,255,255,0.3);
          border-top-color: #fff;
          border-radius: 50%;
          animation: fu-spin 0.7s linear infinite;
        }
        @keyframes fu-spin { to { transform: rotate(360deg); } }

        .fu-constraints {
          display: flex;
          gap: 16px;
          margin-top: 16px;
          padding-top: 16px;
          border-top: 1px solid var(--line);
        }

        .fu-constraint {
          display: flex;
          align-items: center;
          gap: 6px;
          font-size: 11px;
          color: var(--ink2);
          font-family: var(--mono);
        }

        .fu-dot {
          width: 5px; height: 5px;
          border-radius: 50%;
          background: var(--line);
          flex-shrink: 0;
        }
      `}</style>

      <div className="fu-root">
        <div className="fu-card">

          {/* Header */}
          <div className="fu-header">
            <div className="fu-header-left">
              <h2>Upload dataset</h2>
              <p>CSV files only · max 10 MB</p>
            </div>
            <span className="fu-badge">STEP 1 OF 3</span>
          </div>

          {/* Body */}
          <div className="fu-body">

            {/* Drop zone */}
            <div
              className={`fu-zone ${dragging ? 'drag' : ''} ${file ? 'has-file' : ''}`}
              onClick={() => !file && inputRef.current?.click()}
              onDrop={handleDrop}
              onDragOver={handleDragOver}
              onDragLeave={handleDragLeave}
            >
              <input
                ref={inputRef}
                type="file"
                accept=".csv"
                style={{ display: 'none' }}
                onChange={handleChange}
              />

              <div className="fu-zone-icon">
                {file ? (
                  <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                    <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"
                      stroke="#2563eb" strokeWidth="1.5" strokeLinecap="round"/>
                    <polyline points="14,2 14,8 20,8"
                      stroke="#2563eb" strokeWidth="1.5" strokeLinecap="round"/>
                    <line x1="8" y1="13" x2="16" y2="13"
                      stroke="#2563eb" strokeWidth="1.5" strokeLinecap="round"/>
                    <line x1="8" y1="17" x2="13" y2="17"
                      stroke="#2563eb" strokeWidth="1.5" strokeLinecap="round"/>
                  </svg>
                ) : (
                  <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                    <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"
                      stroke="#888" strokeWidth="1.5" strokeLinecap="round"/>
                    <polyline points="17 8 12 3 7 8"
                      stroke="#888" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round"/>
                    <line x1="12" y1="3" x2="12" y2="15"
                      stroke="#888" strokeWidth="1.5" strokeLinecap="round"/>
                  </svg>
                )}
              </div>

              {file ? (
                <>
                  <p className="fu-zone-title" style={{ color: '#2563eb' }}>File ready to upload</p>
                  <p className="fu-zone-sub">Click anywhere below to change</p>
                </>
              ) : (
                <>
                  <p className="fu-zone-title">Drop your CSV here</p>
                  <p className="fu-zone-sub">or click to browse files</p>
                </>
              )}
            </div>

            {/* File pill */}
            {file && !done && (
              <div className="fu-file-pill">
                <div className="fu-file-icon">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
                    <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"
                      stroke="#2563eb" strokeWidth="1.5" strokeLinecap="round"/>
                    <polyline points="14,2 14,8 20,8"
                      stroke="#2563eb" strokeWidth="1.5" strokeLinecap="round"/>
                  </svg>
                </div>
                <div style={{ minWidth: 0 }}>
                  <p className="fu-file-name">{file.name}</p>
                  <p className="fu-file-meta">{(file.size / 1024).toFixed(1)} KB</p>
                </div>
                <button className="fu-file-clear" onClick={reset} title="Remove file">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                    <line x1="18" y1="6" x2="6" y2="18" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
                    <line x1="6"  y1="6" x2="18" y2="18" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
                  </svg>
                </button>
              </div>
            )}

            {/* Progress */}
            {loading && (
              <div className="fu-progress-wrap">
                <div className="fu-progress-row">
                  <span>Uploading…</span>
                  <span>{Math.round(progress)}%</span>
                </div>
                <div className="fu-progress-track">
                  <div className="fu-progress-bar" style={{ width: `${progress}%` }} />
                </div>
              </div>
            )}

            {/* Error */}
            {error && (
              <div className="fu-error">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" style={{ flexShrink: 0 }}>
                  <circle cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="1.5"/>
                  <line x1="12" y1="8" x2="12" y2="12" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/>
                  <line x1="12" y1="16" x2="12.01" y2="16" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
                </svg>
                {error}
              </div>
            )}

            {/* Success */}
            {done && (
              <div className="fu-success">
                <div className="fu-success-icon">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
                    <polyline points="20 6 9 17 4 12"
                      stroke="#fff" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round"/>
                  </svg>
                </div>
                <div>
                  <p>Upload complete</p>
                  <span>{file?.name} is ready to query</span>
                </div>
              </div>
            )}
          </div>

          {/* Footer */}
          <div className="fu-footer">
            {done ? (
              <button className="fu-btn fu-btn-ghost" onClick={reset}>
                Upload another file
              </button>
            ) : (
              <button
                className="fu-btn fu-btn-primary"
                onClick={handleUpload}
                disabled={!file || loading}
              >
                {loading ? (
                  <><div className="fu-spinner" /> Uploading…</>
                ) : (
                  <>
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
                      <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"
                        stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
                      <polyline points="17 8 12 3 7 8"
                        stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
                      <line x1="12" y1="3" x2="12" y2="15"
                        stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
                    </svg>
                    Upload file
                  </>
                )}
              </button>
            )}

            <div className="fu-constraints">
              <div className="fu-constraint"><span className="fu-dot"/> CSV format only</div>
              <div className="fu-constraint"><span className="fu-dot"/> Max 10 MB</div>
              <div className="fu-constraint"><span className="fu-dot"/> UTF-8 encoded</div>
            </div>
          </div>

        </div>
      </div>
    </>
  );
}
