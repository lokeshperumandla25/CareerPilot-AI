import { useEffect, useState } from "react";
import {
  uploadResume,
  getUploadedResumes,
  downloadUploadedResume,
  deleteUploadedResume,
} from "../services/uploadedResumeService";

function UploadedResumes() {
  const [file, setFile] = useState(null);
  const [resumes, setResumes] = useState([]);
  const [loading, setLoading] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    loadResumes();
  }, []);

  const loadResumes = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await getUploadedResumes();
      setResumes(response.data.content || []);
    } catch (err) {
      console.error("Failed to load uploaded resumes:", err);
      setError(
        err.response?.data?.message || "Failed to load uploaded resumes."
      );
    } finally {
      setLoading(false);
    }
  };

  const handleUpload = async (event) => {
    event.preventDefault();

    if (!file) {
      setError("Please select a PDF or DOCX file.");
      return;
    }

    try {
      setUploading(true);
      setError("");
      setMessage("");

      await uploadResume(file);

      setFile(null);
      event.target.reset();

      setMessage("Resume uploaded successfully.");
      await loadResumes();
    } catch (err) {
      console.error("Resume upload failed:", err);
      setError(
        err.response?.data?.message || "Resume upload failed. Please try again."
      );
    } finally {
      setUploading(false);
    }
  };

  const handleDownload = async (resume) => {
    try {
      setError("");

      const response = await downloadUploadedResume(resume.id);
      const blobUrl = window.URL.createObjectURL(
        new Blob([response.data], {
          type: response.headers["content-type"] || "application/octet-stream",
        })
      );

      const link = document.createElement("a");
      link.href = blobUrl;
      link.download = resume.originalFilename;
      document.body.appendChild(link);
      link.click();
      link.remove();

      window.URL.revokeObjectURL(blobUrl);
    } catch (err) {
      console.error("Resume download failed:", err);
      setError("Failed to download resume.");
    }
  };

  const handleDelete = async (resume) => {
    const confirmed = window.confirm(
      `Are you sure you want to delete "${resume.originalFilename}"?`
    );

    if (!confirmed) {
      return;
    }

    try {
      setError("");
      await deleteUploadedResume(resume.id);
      setMessage("Resume deleted successfully.");
      await loadResumes();
    } catch (err) {
      console.error("Resume deletion failed:", err);
      setError("Failed to delete resume.");
    }
  };

  const formatFileSize = (bytes) => {
    if (bytes < 1024) return `${bytes} B`;
    if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
    return `${(bytes / (1024 * 1024)).toFixed(2)} MB`;
  };

  return (
    <div className="container mt-5 mb-5">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 className="text-primary">Uploaded Resumes</h2>

        <button
          className="btn btn-outline-secondary"
          onClick={loadResumes}
          disabled={loading}
        >
          {loading ? "Refreshing..." : "Refresh"}
        </button>
      </div>

      <div className="card shadow-sm p-4 mb-4">
        <h5 className="mb-3">Upload a Resume</h5>

        <form onSubmit={handleUpload}>
          <div className="mb-3">
            <label htmlFor="resumeFile" className="form-label">
              Select PDF or DOCX (maximum 5 MB)
            </label>

            <input
              id="resumeFile"
              type="file"
              className="form-control"
              accept=".pdf,.docx,application/pdf,application/vnd.openxmlformats-officedocument.wordprocessingml.document"
              onChange={(event) => setFile(event.target.files[0] || null)}
            />
          </div>

          <button
            type="submit"
            className="btn btn-primary"
            disabled={uploading || !file}
          >
            {uploading ? "Uploading..." : "Upload Resume"}
          </button>
        </form>
      </div>

      {message && (
        <div className="alert alert-success" role="alert">
          {message}
        </div>
      )}

      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}

      <div className="card shadow-sm p-4">
        <h5 className="mb-3">My Uploaded Files</h5>

        {loading ? (
          <p>Loading uploaded resumes...</p>
        ) : resumes.length === 0 ? (
          <p className="text-muted mb-0">No uploaded resumes found.</p>
        ) : (
          <div className="table-responsive">
            <table className="table table-striped table-hover align-middle">
              <thead>
                <tr>
                  <th>Filename</th>
                  <th>Size</th>
                  <th>Status</th>
                  <th>Uploaded At</th>
                  <th>Actions</th>
                </tr>
              </thead>

              <tbody>
                {resumes.map((resume) => (
                  <tr key={resume.id}>
                    <td>{resume.originalFilename}</td>
                    <td>{formatFileSize(resume.fileSize)}</td>
                    <td>{resume.status}</td>
                    <td>
                      {resume.createdAt
                        ? new Date(resume.createdAt).toLocaleString()
                        : "-"}
                    </td>
                    <td>
                      <div className="d-flex gap-2">
                        <button
                          className="btn btn-sm btn-success"
                          onClick={() => handleDownload(resume)}
                        >
                          Download
                        </button>

                        <button
                          className="btn btn-sm btn-danger"
                          onClick={() => handleDelete(resume)}
                        >
                          Delete
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}

export default UploadedResumes;
