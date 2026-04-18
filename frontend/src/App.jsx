import { useState } from 'react';
import FileUpload from './components/FileUpload';
import UploadSuccess from './components/UploadSuccess';
import QueryInput from './components/QueryInput';
import ChartDisplay from './components/ChartDisplay';
import SummaryCard from './components/SummaryCard';
import { sendQuery } from './services/api';

const STEPS = ['Upload', 'Query', 'Insights'];

export default function App() {
  const [uploadedFile, setUploadedFile] = useState(null);
  const [queryResult,  setQueryResult]  = useState(null);
  const [queryLoading, setQueryLoading] = useState(false);
  const [queryError,   setQueryError]   = useState(null);
  const [queryHistory, setQueryHistory] = useState([]);

  const activeStep = !uploadedFile ? 0 : !queryResult ? 1 : 2;

  const handleQuery = async (query) => {
    if (!uploadedFile?.fileId) return;
    setQueryLoading(true);
    setQueryError(null);
    try {
      const result = await sendQuery(query, uploadedFile.fileId);
      setQueryResult(result);
      setQueryHistory(h => [{ query, result }, ...h].slice(0, 8));
    } catch (err) {
      setQueryError(err.message || 'Query failed');
    } finally {
      setQueryLoading(false);
    }
  };

  const handleReset = () => {
    setUploadedFile(null);
    setQueryResult(null);
    setQueryError(null);
    setQueryHistory([]);
  };

  return (
    <>
      <style>{`
        @import url('https://fonts.googleapis.com/css2?family=Playfair+Display:wght@400;500;600;700&family=Epilogue:wght@300;400;500;600&family=Fira+Code:wght@300;400;500&display=swap');

        *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }

        :root {
          --bg:       #0c0c0e;
          --surface:  #141418;
          --surface2: #1c1c22;
          --border:   #2a2a32;
          --border2:  #38383f;
          --text:     #e8e8ec;
          --text2:    #8888a0;
          --text3:    #55556a;
          --accent:   #f0c060;
          --accent2:  #e07830;
          --green:    #4ade80;
          --red:      #f87171;
          --blue:     #60a5fa;
          --serif:    'Playfair Display', Georgia, serif;
          --sans:     'Epilogue', sans-serif;
          --mono:     'Fira Code', monospace;
          --r:        12px;
          --r-lg:     18px;
        }

        body {
          background: var(--bg);
          color: var(--text);
          font-family: var(--sans);
          min-height: 100vh;
          -webkit-font-smoothing: antialiased;
        }

        /* ── Layout ── */
        .app-shell {
          min-height: 100vh;
          display: grid;
          grid-template-rows: auto 1fr;
        }

        /* ── Topbar ── */
        .topbar {
          border-bottom: 1px solid var(--border);
          background: var(--surface);
          padding: 0 40px;
          display: flex;
          align-items: center;
          justify-content: space-between;
          height: 64px;
          position: sticky;
          top: 0;
          z-index: 10;
        }

        .topbar-brand {
          display: flex;
          align-items: baseline;
          gap: 10px;
        }

        .topbar-brand h1 {
          font-family: var(--serif);
          font-size: 20px;
          font-weight: 600;
          color: var(--text);
          letter-spacing: -0.3px;
        }

        .topbar-brand span {
          font-family: var(--mono);
          font-size: 10px;
          color: var(--accent);
          background: rgba(240,192,96,0.1);
          border: 1px solid rgba(240,192,96,0.2);
          padding: 2px 8px;
          border-radius: 100px;
          letter-spacing: 0.5px;
        }

        .topbar-steps {
          display: flex;
          align-items: center;
          gap: 0;
        }

        .step-item {
          display: flex;
          align-items: center;
          gap: 8px;
          padding: 0 16px;
          position: relative;
        }

        .step-item + .step-item::before {
          content: '';
          position: absolute;
          left: 0;
          top: 50%;
          transform: translateY(-50%);
          width: 1px;
          height: 16px;
          background: var(--border2);
        }

        .step-num {
          width: 22px;
          height: 22px;
          border-radius: 50%;
          border: 1px solid var(--border2);
          display: flex;
          align-items: center;
          justify-content: center;
          font-family: var(--mono);
          font-size: 10px;
          color: var(--text3);
          transition: all 0.2s;
          flex-shrink: 0;
        }

        .step-item.active .step-num {
          background: var(--accent);
          border-color: var(--accent);
          color: #0c0c0e;
          font-weight: 600;
        }

        .step-item.done .step-num {
          background: transparent;
          border-color: var(--green);
          color: var(--green);
        }

        .step-label {
          font-size: 12px;
          color: var(--text3);
          font-weight: 500;
          transition: color 0.2s;
        }

        .step-item.active .step-label { color: var(--text); }
        .step-item.done  .step-label { color: var(--text2); }

        .topbar-reset {
          background: none;
          border: 1px solid var(--border2);
          color: var(--text2);
          font-family: var(--mono);
          font-size: 11px;
          padding: 6px 14px;
          border-radius: 8px;
          cursor: pointer;
          transition: all 0.15s;
        }
        .topbar-reset:hover { border-color: var(--border2); color: var(--text); background: var(--surface2); }

        /* ── Main content ── */
        .main-content {
          display: grid;
          grid-template-columns: 360px 1fr;
          gap: 0;
          min-height: calc(100vh - 64px);
        }

        /* ── Left sidebar ── */
        .sidebar {
          border-right: 1px solid var(--border);
          background: var(--surface);
          display: flex;
          flex-direction: column;
          overflow: hidden;
        }

        .sidebar-section {
          padding: 28px;
          border-bottom: 1px solid var(--border);
        }

        .sidebar-label {
          font-family: var(--mono);
          font-size: 10px;
          color: var(--text3);
          letter-spacing: 1px;
          text-transform: uppercase;
          margin-bottom: 16px;
          display: flex;
          align-items: center;
          gap: 8px;
        }

        .sidebar-label::after {
          content: '';
          flex: 1;
          height: 1px;
          background: var(--border);
        }

        /* ── File info in sidebar ── */
        .file-info-card {
          background: var(--surface2);
          border: 1px solid var(--border);
          border-radius: var(--r);
          padding: 14px;
          animation: fade-up 0.3s ease;
        }

        .file-info-name {
          font-family: var(--mono);
          font-size: 12px;
          color: var(--accent);
          font-weight: 500;
          margin-bottom: 10px;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .file-info-grid {
          display: grid;
          grid-template-columns: 1fr 1fr;
          gap: 8px;
        }

        .file-info-stat {
          background: var(--surface);
          border-radius: 8px;
          padding: 10px;
        }

        .file-info-stat-val {
          font-family: var(--mono);
          font-size: 18px;
          font-weight: 500;
          color: var(--text);
          line-height: 1;
          margin-bottom: 3px;
        }

        .file-info-stat-label {
          font-size: 10px;
          color: var(--text3);
          font-family: var(--mono);
        }

        /* ── Column list ── */
        .column-list {
          display: flex;
          flex-direction: column;
          gap: 6px;
          max-height: 240px;
          overflow-y: auto;
        }

        .column-list::-webkit-scrollbar { width: 3px; }
        .column-list::-webkit-scrollbar-track { background: transparent; }
        .column-list::-webkit-scrollbar-thumb { background: var(--border2); border-radius: 3px; }

        .column-pill {
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 8px 10px;
          background: var(--surface2);
          border: 1px solid var(--border);
          border-radius: 8px;
          transition: border-color 0.15s;
        }

        .column-pill:hover { border-color: var(--border2); }

        .column-pill-name {
          font-family: var(--mono);
          font-size: 12px;
          color: var(--text);
        }

        .column-type-badge {
          font-family: var(--mono);
          font-size: 9px;
          padding: 2px 7px;
          border-radius: 100px;
          font-weight: 500;
        }

        .type-NUMBER  { background: rgba(96,165,250,0.12); color: var(--blue); }
        .type-STRING  { background: rgba(74,222,128,0.1);  color: var(--green); }
        .type-DATE    { background: rgba(240,192,96,0.1);  color: var(--accent); }
        .type-BOOLEAN { background: rgba(224,120,48,0.1);  color: var(--accent2); }

        /* ── Query history ── */
        .history-list {
          display: flex;
          flex-direction: column;
          gap: 4px;
          flex: 1;
          overflow-y: auto;
          padding: 16px;
        }

        .history-item {
          padding: 9px 12px;
          border-radius: 8px;
          background: none;
          border: 1px solid transparent;
          cursor: pointer;
          text-align: left;
          transition: all 0.12s;
          width: 100%;
        }

        .history-item:hover {
          background: var(--surface2);
          border-color: var(--border);
        }

        .history-query {
          font-size: 12px;
          color: var(--text2);
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
          display: block;
          font-family: var(--sans);
        }

        .history-time {
          font-size: 10px;
          color: var(--text3);
          font-family: var(--mono);
          margin-top: 2px;
          display: block;
        }

        /* ── Right panel ── */
        .right-panel {
          display: flex;
          flex-direction: column;
          overflow: hidden;
        }

        .right-inner {
          flex: 1;
          overflow-y: auto;
          padding: 36px 40px;
          display: flex;
          flex-direction: column;
          gap: 24px;
        }

        /* ── Empty state ── */
        .empty-state {
          flex: 1;
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          text-align: center;
          padding: 60px 40px;
          gap: 16px;
          animation: fade-up 0.4s ease;
        }

        .empty-icon {
          width: 72px;
          height: 72px;
          border: 1px solid var(--border);
          border-radius: var(--r-lg);
          display: flex;
          align-items: center;
          justify-content: center;
          background: var(--surface);
          margin-bottom: 8px;
        }

        .empty-state h2 {
          font-family: var(--serif);
          font-size: 26px;
          font-weight: 600;
          color: var(--text);
          letter-spacing: -0.4px;
        }

        .empty-state p {
          font-size: 14px;
          color: var(--text2);
          max-width: 300px;
          line-height: 1.6;
        }

        /* ── Result area ── */
        .result-section {
          animation: fade-up 0.35s ease;
        }

        .result-label {
          font-family: var(--mono);
          font-size: 10px;
          color: var(--text3);
          letter-spacing: 1px;
          text-transform: uppercase;
          margin-bottom: 12px;
          display: flex;
          align-items: center;
          gap: 8px;
        }

        .result-label::after {
          content: '';
          flex: 1;
          height: 1px;
          background: var(--border);
        }

        /* ── Query bar (fixed bottom) ── */
        .query-bar {
          border-top: 1px solid var(--border);
          background: var(--surface);
          padding: 16px 40px;
        }

        /* ── Error banner ── */
        .error-banner {
          display: flex;
          align-items: center;
          gap: 10px;
          padding: 12px 16px;
          background: rgba(248,113,113,0.08);
          border: 1px solid rgba(248,113,113,0.2);
          border-radius: var(--r);
          font-size: 13px;
          color: var(--red);
          font-family: var(--mono);
          animation: fade-up 0.2s ease;
        }

        /* ── Component overrides for dark theme ── */
        /* QueryInput */
        .dark-query input {
          background: var(--surface2) !important;
          border-color: var(--border) !important;
          color: var(--text) !important;
          font-family: var(--mono) !important;
          font-size: 13px !important;
          border-radius: 10px !important;
          padding: 12px 16px !important;
        }

        .dark-query input:focus {
          border-color: var(--accent) !important;
          outline: none !important;
          box-shadow: 0 0 0 3px rgba(240,192,96,0.08) !important;
        }

        .dark-query input::placeholder { color: var(--text3) !important; }

        .dark-query button[onClick] {
          background: var(--accent) !important;
          color: #0c0c0e !important;
          font-weight: 700 !important;
          font-family: var(--sans) !important;
          border: none !important;
          border-radius: 10px !important;
          padding: 12px 20px !important;
        }

        /* Animations */
        @keyframes fade-up {
          from { opacity: 0; transform: translateY(10px); }
          to   { opacity: 1; transform: translateY(0); }
        }

        /* Scrollbar global */
        ::-webkit-scrollbar { width: 4px; }
        ::-webkit-scrollbar-track { background: transparent; }
        ::-webkit-scrollbar-thumb { background: var(--border2); border-radius: 4px; }
      `}</style>

      <div className="app-shell">

        {/* ── Topbar ── */}
        <header className="topbar">
          <div className="topbar-brand">
            <h1>Analyst</h1>
            <span>AI · CSV</span>
          </div>

          <nav className="topbar-steps">
            {STEPS.map((label, i) => (
              <div
                key={label}
                className={`step-item ${i === activeStep ? 'active' : ''} ${i < activeStep ? 'done' : ''}`}
              >
                <div className="step-num">
                  {i < activeStep ? (
                    <svg width="10" height="10" viewBox="0 0 24 24" fill="none">
                      <polyline points="20 6 9 17 4 12" stroke="currentColor" strokeWidth="3"
                        strokeLinecap="round" strokeLinejoin="round"/>
                    </svg>
                  ) : i + 1}
                </div>
                <span className="step-label">{label}</span>
              </div>
            ))}
          </nav>

          <button className="topbar-reset" onClick={handleReset}>
            ↺ reset
          </button>
        </header>

        {/* ── Main ── */}
        <div className="main-content">

          {/* ── Sidebar ── */}
          <aside className="sidebar">

            {/* Upload section */}
            <div className="sidebar-section">
              <div className="sidebar-label">dataset</div>
              {!uploadedFile ? (
                <FileUpload onFileUploaded={setUploadedFile} />
              ) : (
                <div className="file-info-card">
                  <div className="file-info-name">{uploadedFile.filename}</div>
                  <div className="file-info-grid">
                    <div className="file-info-stat">
                      <div className="file-info-stat-val">
                        {uploadedFile.rowCount?.toLocaleString() ?? '—'}
                      </div>
                      <div className="file-info-stat-label">rows</div>
                    </div>
                    <div className="file-info-stat">
                      <div className="file-info-stat-val">
                        {uploadedFile.columnCount ?? '—'}
                      </div>
                      <div className="file-info-stat-label">columns</div>
                    </div>
                  </div>
                </div>
              )}
            </div>

            {/* Columns */}
            {uploadedFile?.columns?.length > 0 && (
              <div className="sidebar-section" style={{ flex: '0 0 auto' }}>
                <div className="sidebar-label">columns</div>
                <div className="column-list">
                  {uploadedFile.columns.map((col, i) => (
                    <div key={i} className="column-pill">
                      <span className="column-pill-name">{col.name}</span>
                      <span className={`column-type-badge type-${col.type}`}>
                        {col.type}
                      </span>
                    </div>
                  ))}
                </div>
              </div>
            )}

            {/* Query history */}
            {queryHistory.length > 0 && (
              <>
                <div style={{ padding: '16px 28px 4px' }}>
                  <div className="sidebar-label">history</div>
                </div>
                <div className="history-list">
                  {queryHistory.map((h, i) => (
                    <button
                      key={i}
                      className="history-item"
                      onClick={() => handleQuery(h.query)}
                    >
                      <span className="history-query">{h.query}</span>
                      <span className="history-time">#{queryHistory.length - i}</span>
                    </button>
                  ))}
                </div>
              </>
            )}
          </aside>

          {/* ── Right panel ── */}
          <div className="right-panel">
            <div className="right-inner">

              {/* Empty — no file yet */}
              {!uploadedFile && (
                <div className="empty-state">
                  <div className="empty-icon">
                    <svg width="28" height="28" viewBox="0 0 24 24" fill="none">
                      <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"
                        stroke="#55556a" strokeWidth="1.5" strokeLinecap="round"/>
                      <polyline points="14,2 14,8 20,8"
                        stroke="#55556a" strokeWidth="1.5" strokeLinecap="round"/>
                      <line x1="8" y1="13" x2="16" y2="13"
                        stroke="#55556a" strokeWidth="1.5" strokeLinecap="round"/>
                      <line x1="8" y1="17" x2="13" y2="17"
                        stroke="#55556a" strokeWidth="1.5" strokeLinecap="round"/>
                    </svg>
                  </div>
                  <h2>Upload a dataset to begin</h2>
                  <p>Drop a CSV file in the panel on the left, then ask questions in plain English to get instant chart insights.</p>
                </div>
              )}

              {/* Empty — file uploaded, no query yet */}
              {uploadedFile && !queryResult && !queryLoading && (
                <div className="empty-state">
                  <div className="empty-icon">
                    <svg width="28" height="28" viewBox="0 0 24 24" fill="none">
                      <circle cx="11" cy="11" r="8" stroke="#55556a" strokeWidth="1.5"/>
                      <path d="M21 21l-4.35-4.35" stroke="#55556a" strokeWidth="1.5" strokeLinecap="round"/>
                    </svg>
                  </div>
                  <h2>Ask anything about your data</h2>
                  <p>
                    Try <em style={{ color: 'var(--accent)', fontStyle: 'normal' }}>
                      "Total sales by region"
                    </em> or <em style={{ color: 'var(--accent)', fontStyle: 'normal' }}>
                      "Average order value by category"
                    </em>
                  </p>
                </div>
              )}

              {/* Loading shimmer */}
              {queryLoading && (
                <div className="empty-state">
                  <div style={{ display: 'flex', gap: 6 }}>
                    {[0,1,2].map(i => (
                      <div key={i} style={{
                        width: 8, height: 8, borderRadius: '50%',
                        background: 'var(--accent)',
                        animation: `pulse 1.2s ease-in-out ${i * 0.2}s infinite`,
                      }}/>
                    ))}
                  </div>
                  <p style={{ color: 'var(--text2)', fontSize: 14 }}>
                    Analysing your data…
                  </p>
                  <style>{`
                    @keyframes pulse {
                      0%, 80%, 100% { opacity: 0.2; transform: scale(0.8); }
                      40% { opacity: 1; transform: scale(1.2); }
                    }
                  `}</style>
                </div>
              )}

              {/* Error */}
              {queryError && !queryLoading && (
                <div className="error-banner">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" style={{ flexShrink: 0 }}>
                    <circle cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="1.5"/>
                    <line x1="12" y1="8" x2="12" y2="12" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/>
                    <line x1="12" y1="16" x2="12.01" y2="16" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
                  </svg>
                  {queryError}
                </div>
              )}

              {/* Results */}
              {queryResult && !queryLoading && (
                <>
                  <div className="result-section">
                    <div className="result-label">ai insight</div>
                    <SummaryCard summary={queryResult.summary} />
                  </div>

                  <div className="result-section">
                    <div className="result-label">
                      chart · {queryResult.chartData?.type ?? 'bar'}
                    </div>
                    <ChartDisplay chartData={queryResult.chartData} />
                  </div>

                  {queryResult.tableData?.length > 0 && (
                    <div className="result-section">
                      <div className="result-label">data table</div>
                      <div style={{
                        background: 'var(--surface)',
                        border: '1px solid var(--border)',
                        borderRadius: 'var(--r)',
                        overflow: 'auto',
                        maxHeight: 300,
                      }}>
                        <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 12 }}>
                          <thead>
                            <tr style={{ borderBottom: '1px solid var(--border)' }}>
                              {Object.keys(queryResult.tableData[0]).map(k => (
                                <th key={k} style={{
                                  padding: '10px 16px',
                                  textAlign: 'left',
                                  fontFamily: 'var(--mono)',
                                  fontSize: 10,
                                  color: 'var(--text3)',
                                  letterSpacing: '0.5px',
                                  textTransform: 'uppercase',
                                  fontWeight: 400,
                                  whiteSpace: 'nowrap',
                                }}>
                                  {k}
                                </th>
                              ))}
                            </tr>
                          </thead>
                          <tbody>
                            {queryResult.tableData.map((row, i) => (
                              <tr key={i} style={{
                                borderBottom: '1px solid var(--border)',
                                transition: 'background 0.1s',
                              }}
                                onMouseEnter={e => e.currentTarget.style.background = 'var(--surface2)'}
                                onMouseLeave={e => e.currentTarget.style.background = 'transparent'}
                              >
                                {Object.values(row).map((val, j) => (
                                  <td key={j} style={{
                                    padding: '9px 16px',
                                    fontFamily: 'var(--mono)',
                                    color: 'var(--text2)',
                                    whiteSpace: 'nowrap',
                                  }}>
                                    {typeof val === 'number'
                                      ? val.toLocaleString(undefined, { maximumFractionDigits: 2 })
                                      : String(val)}
                                  </td>
                                ))}
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    </div>
                  )}
                </>
              )}
            </div>

            {/* Fixed query bar at bottom */}
            {uploadedFile && (
              <div className="query-bar dark-query">
                <QueryInput onQuery={handleQuery} loading={queryLoading} />
              </div>
            )}
          </div>
        </div>
      </div>
    </>
  );
}
