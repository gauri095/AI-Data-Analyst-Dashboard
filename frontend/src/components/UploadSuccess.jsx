import React from 'react';

export default function UploadSuccess({ fileData }) {
    if (!fileData) return null;

    return (
        <div className="mt-6 p-4 bg-green-50 border border-green-200 rounded-lg">
            <h3 className="text-lg font-semibold text-green-800 mb-3">
                ✅ File Uploaded Successfully
            </h3>
            
            <div className="space-y-2">
                <p><strong>File ID:</strong> {fileData.fileId}</p>
                <p><strong>Filename:</strong> {fileData.filename}</p>
                <p><strong>Rows:</strong> {fileData.rowCount}</p>
                <p><strong>Columns:</strong> {fileData.columnCount}</p>
            </div>

            <div className="mt-4">
                <h4 className="font-semibold mb-2">Column Details:</h4>
                <div className="space-y-1">
                    {fileData.columns.map((col, idx) => (
                        <div key={idx} className="text-sm text-gray-700">
                            <span className="font-mono">{col.name}</span>
                            {' '}
                            <span className="text-blue-600">({col.type})</span>
                        </div>
                    ))}
                </div>
            </div>
        </div>
    );
}