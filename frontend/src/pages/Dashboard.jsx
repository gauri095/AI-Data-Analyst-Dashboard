// FIX: was completely empty
import { useFileUpload } from '../hooks/useFileUpload';
import { useAnalysis }   from '../hooks/useAnalysis';
import FileUpload        from '../components/FileUpload';
import UploadSuccess     from '../components/UploadSuccess';
import QueryInput        from '../components/QueryInput';
import ChartDisplay      from '../components/ChartDisplay';
import SummaryCard       from '../components/SummaryCard';

export default function Dashboard() {
  const { uploadedFile, upload } = useFileUpload();
  const { result, loading, error, query } = useAnalysis(uploadedFile?.fileId);

  return (
    <div className="space-y-6">
      <FileUpload onFileUploaded={upload} />
      {uploadedFile && <UploadSuccess fileData={uploadedFile} />}
      {uploadedFile && <QueryInput onQuery={query} loading={loading} />}
      {error && (
        <div className="p-4 bg-red-50 border border-red-200 rounded-lg text-red-700 text-sm">
          {error}
        </div>
      )}
      {result && (
        <div className="space-y-4">
          <SummaryCard summary={result.summary} />
          <ChartDisplay chartData={result.chartData} />
        </div>
      )}
    </div>
  );
}
