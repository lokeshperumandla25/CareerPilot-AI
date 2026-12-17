import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getUploadedResumes } from "../services/uploadedResumeService";
import { getJobDescriptions } from "../services/jobDescriptionService";
import { matchResumeToJobDescription } from "../services/resumeMatchService";

function ResumeMatching() {
  const [resumes, setResumes] = useState([]);
  const [jobDescriptions, setJobDescriptions] = useState([]);
  const [resumeId, setResumeId] = useState("");
  const [jobDescriptionId, setJobDescriptionId] = useState("");
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(true);
  const [matching, setMatching] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    loadOptions();
  }, []);

  const loadOptions = async () => {
    try {
      setLoading(true);
      setError("");

      const [resumeResponse, jobResponse] = await Promise.all([
        getUploadedResumes(0, 100),
        getJobDescriptions(0, 100),
      ]);

      const uploadedResumes = resumeResponse.data.content || [];
      const savedJobs = jobResponse.data.content || [];

      setResumes(
        uploadedResumes.filter((resume) => resume.status === "PARSED")
      );
      setJobDescriptions(savedJobs);
    } catch (err) {
      console.error("Failed to load resume matching options:", err);
      setError(
        err.response?.data?.message ||
          "Failed to load resumes and job descriptions."
      );
    } finally {
      setLoading(false);
    }
  };

  const handleMatch = async (event) => {
    event.preventDefault();

    if (!resumeId || !jobDescriptionId) {
      setError("Please select both a parsed resume and a job description.");
      return;
    }

    try {
      setMatching(true);
      setError("");
      setResult(null);

      const response = await matchResumeToJobDescription(
        Number(resumeId),
        Number(jobDescriptionId)
      );

      setResult(response.data);
    } catch (err) {
      console.error("Resume matching failed:", err);
      setError(
        err.response?.data?.message ||
          "Resume matching failed. Please try again."
      );
    } finally {
      setMatching(false);
    }
  };

  const selectedResume = resumes.find(
    (resume) => String(resume.id) === resumeId
  );

  const selectedJob = jobDescriptions.find(
    (job) => String(job.id) === jobDescriptionId
  );

  return (
    <div className="container mt-5 mb-5">
      <div className="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-4">
        <div>
          <h2 className="text-primary mb-1">AI Resume Matching</h2>
          <p className="text-muted mb-0">
            Compare your parsed resume against a saved job description.
          </p>
        </div>

        <button
          type="button"
          className="btn btn-outline-secondary"
          onClick={loadOptions}
          disabled={loading || matching}
        >
          {loading ? "Loading..." : "Refresh"}
        </button>
      </div>

      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}

      {loading ? (
        <div className="card shadow-sm p-4">
          <p className="mb-0">Loading resumes and job descriptions...</p>
        </div>
      ) : (
        <>
          {resumes.length === 0 && (
            <div className="alert alert-warning">
              <h5>No parsed resumes available</h5>
              <p className="mb-2">
                Upload a PDF or DOCX resume. It must have PARSED status before
                it can be used for matching.
              </p>
              <Link to="/uploaded-resumes" className="btn btn-primary btn-sm">
                Upload Resume
              </Link>
            </div>
          )}

          {jobDescriptions.length === 0 && (
            <div className="alert alert-warning">
              <h5>No saved job descriptions available</h5>
              <p className="mb-2">
                Add the job description you want to compare against your resume.
              </p>
              <Link to="/job-descriptions" className="btn btn-primary btn-sm">
                Add Job Description
              </Link>
            </div>
          )}

          <div className="card shadow-sm p-4 mb-4">
            <h5 className="mb-3">Select Resume and Job</h5>

            <form onSubmit={handleMatch}>
              <div className="mb-3">
                <label htmlFor="resumeId" className="form-label">
                  Parsed Resume *
                </label>

                <select
                  id="resumeId"
                  className="form-select"
                  value={resumeId}
                  onChange={(event) => {
                    setResumeId(event.target.value);
                    setResult(null);
                    setError("");
                  }}
                  disabled={matching || resumes.length === 0}
                  required
                >
                  <option value="">Select a parsed resume</option>
                  {resumes.map((resume) => (
                    <option key={resume.id} value={resume.id}>
                      {resume.originalFilename}
                    </option>
                  ))}
                </select>
              </div>

              <div className="mb-3">
                <label htmlFor="jobDescriptionId" className="form-label">
                  Job Description *
                </label>

                <select
                  id="jobDescriptionId"
                  className="form-select"
                  value={jobDescriptionId}
                  onChange={(event) => {
                    setJobDescriptionId(event.target.value);
                    setResult(null);
                    setError("");
                  }}
                  disabled={matching || jobDescriptions.length === 0}
                  required
                >
                  <option value="">Select a job description</option>
                  {jobDescriptions.map((job) => (
                    <option key={job.id} value={job.id}>
                      {job.title} - {job.company}
                    </option>
                  ))}
                </select>
              </div>

              <button
                type="submit"
                className="btn btn-primary"
                disabled={
                  matching ||
                  !resumeId ||
                  !jobDescriptionId ||
                  resumes.length === 0 ||
                  jobDescriptions.length === 0
                }
              >
                {matching ? "Analyzing Resume..." : "Match Resume"}
              </button>
            </form>
          </div>
        </>
      )}

      {result && (
        <div className="card shadow-sm p-4">
          <h4 className="text-primary mb-3">Resume Match Report</h4>

          <div className="row mb-4">
            <div className="col-md-6 mb-3">
              <div className="border rounded p-3 h-100">
                <small className="text-muted">Resume</small>
                <p className="fw-bold mb-0">
                  {selectedResume?.originalFilename || "Selected resume"}
                </p>
              </div>
            </div>

            <div className="col-md-6 mb-3">
              <div className="border rounded p-3 h-100">
                <small className="text-muted">Job</small>
                <p className="fw-bold mb-0">
                  {selectedJob
                    ? `${selectedJob.title} - ${selectedJob.company}`
                    : "Selected job"}
                </p>
              </div>
            </div>
          </div>

          <div className="border rounded p-4 text-center mb-4">
            <small className="text-muted">AI Match Score</small>
            <h1 className="display-4 fw-bold text-primary mb-0">
              {result.matchScore}%
            </h1>
            <small className="text-muted">
              Alignment with the saved job description, not a hiring probability.
            </small>
          </div>

          <div className="mb-4">
            <h5>Summary</h5>
            <p style={{ whiteSpace: "pre-wrap" }}>
              {result.summary}
            </p>
          </div>

          <div className="row">
            <div className="col-md-6 mb-3">
              <div className="border rounded p-3 h-100">
                <h5 className="text-success">Matched Skills</h5>
                {result.matchedSkills?.length > 0 ? (
                  <ul className="mb-0">
                    {result.matchedSkills.map((skill, index) => (
                      <li key={`${skill}-${index}`}>{skill}</li>
                    ))}
                  </ul>
                ) : (
                  <p className="text-muted mb-0">No matched skills returned.</p>
                )}
              </div>
            </div>

            <div className="col-md-6 mb-3">
              <div className="border rounded p-3 h-100">
                <h5 className="text-danger">Missing Skills</h5>
                {result.missingSkills?.length > 0 ? (
                  <ul className="mb-0">
                    {result.missingSkills.map((skill, index) => (
                      <li key={`${skill}-${index}`}>{skill}</li>
                    ))}
                  </ul>
                ) : (
                  <p className="text-muted mb-0">No missing skills returned.</p>
                )}
              </div>
            </div>
          </div>

          <div className="mt-3">
            <h5>Suggestions</h5>
            {result.suggestions?.length > 0 ? (
              <ul>
                {result.suggestions.map((suggestion, index) => (
                  <li key={`${suggestion}-${index}`}>{suggestion}</li>
                ))}
              </ul>
            ) : (
              <p className="text-muted">No suggestions returned.</p>
            )}
          </div>

          <small className="text-muted">
            AI-generated analysis can be inaccurate. Verify every suggestion
            against your actual experience before changing your resume.
          </small>
        </div>
      )}
    </div>
  );
}

export default ResumeMatching;
