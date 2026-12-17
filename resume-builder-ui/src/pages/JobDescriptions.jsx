import { useEffect, useState } from "react";
import {
  createJobDescription,
  getJobDescriptions,
  updateJobDescription,
  deleteJobDescription,
} from "../services/jobDescriptionService";

const initialForm = {
  title: "",
  company: "",
  location: "",
  description: "",
};

function JobDescriptions() {
  const [jobDescriptions, setJobDescriptions] = useState([]);
  const [form, setForm] = useState(initialForm);
  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  useEffect(() => {
    loadJobDescriptions();
  }, []);

  const loadJobDescriptions = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await getJobDescriptions();
      setJobDescriptions(response.data.content || []);
    } catch (err) {
      console.error("Failed to load job descriptions:", err);
      setError(
        err.response?.data?.message ||
          "Failed to load job descriptions."
      );
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (event) => {
    const { name, value } = event.target;

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }));
  };

  const resetForm = () => {
    setForm(initialForm);
    setEditingId(null);
  };

  const handleSubmit = async (event) => {
    event.preventDefault();

    setError("");
    setMessage("");

    if (
      !form.title.trim() ||
      !form.company.trim() ||
      !form.description.trim()
    ) {
      setError("Title, company, and job description are required.");
      return;
    }

    const payload = {
      title: form.title.trim(),
      company: form.company.trim(),
      location: form.location.trim(),
      description: form.description.trim(),
    };

    try {
      setSaving(true);

      if (editingId !== null) {
        await updateJobDescription(editingId, payload);
        setMessage("Job description updated successfully.");
      } else {
        await createJobDescription(payload);
        setMessage("Job description created successfully.");
      }

      resetForm();
      await loadJobDescriptions();
    } catch (err) {
      console.error("Failed to save job description:", err);

      setError(
        err.response?.data?.message ||
          "Failed to save job description. Please try again."
      );
    } finally {
      setSaving(false);
    }
  };

  const handleEdit = (job) => {
    setForm({
      title: job.title || "",
      company: job.company || "",
      location: job.location || "",
      description: job.description || "",
    });

    setEditingId(job.id);
    setError("");
    setMessage("");

    window.scrollTo({
      top: 0,
      behavior: "smooth",
    });
  };

  const handleDelete = async (job) => {
    const confirmed = window.confirm(
      `Delete the job description "${job.title}" at "${job.company}"?`
    );

    if (!confirmed) {
      return;
    }

    try {
      setError("");
      setMessage("");

      await deleteJobDescription(job.id);

      if (editingId === job.id) {
        resetForm();
      }

      setMessage("Job description deleted successfully.");
      await loadJobDescriptions();
    } catch (err) {
      console.error("Failed to delete job description:", err);

      setError(
        err.response?.data?.message ||
          "Failed to delete job description."
      );
    }
  };

  return (
    <div className="container mt-5 mb-5">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h2 className="text-primary mb-1">Job Descriptions</h2>
          <p className="text-muted mb-0">
            Save job descriptions to compare them with your uploaded resumes.
          </p>
        </div>

        <button
          type="button"
          className="btn btn-outline-secondary"
          onClick={loadJobDescriptions}
          disabled={loading}
        >
          {loading ? "Refreshing..." : "Refresh"}
        </button>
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

      <div className="card shadow-sm p-4 mb-4">
        <h5 className="mb-3">
          {editingId !== null ? "Edit Job Description" : "Add Job Description"}
        </h5>

        <form onSubmit={handleSubmit}>
          <div className="row">
            <div className="col-md-6 mb-3">
              <label htmlFor="title" className="form-label">
                Job Title *
              </label>

              <input
                id="title"
                name="title"
                type="text"
                className="form-control"
                maxLength={150}
                value={form.title}
                onChange={handleChange}
                required
              />
            </div>

            <div className="col-md-6 mb-3">
              <label htmlFor="company" className="form-label">
                Company *
              </label>

              <input
                id="company"
                name="company"
                type="text"
                className="form-control"
                maxLength={150}
                value={form.company}
                onChange={handleChange}
                required
              />
            </div>

            <div className="col-12 mb-3">
              <label htmlFor="location" className="form-label">
                Location
              </label>

              <input
                id="location"
                name="location"
                type="text"
                className="form-control"
                maxLength={150}
                value={form.location}
                onChange={handleChange}
                placeholder="Example: Hyderabad"
              />
            </div>

            <div className="col-12 mb-3">
              <label htmlFor="description" className="form-label">
                Full Job Description *
              </label>

              <textarea
                id="description"
                name="description"
                className="form-control"
                rows={7}
                value={form.description}
                onChange={handleChange}
                placeholder="Paste the complete job description here..."
                required
              />
            </div>
          </div>

          <div className="d-flex gap-2">
            <button
              type="submit"
              className="btn btn-primary"
              disabled={saving}
            >
              {saving
                ? "Saving..."
                : editingId !== null
                  ? "Update Job Description"
                  : "Save Job Description"}
            </button>

            {editingId !== null && (
              <button
                type="button"
                className="btn btn-outline-secondary"
                onClick={resetForm}
                disabled={saving}
              >
                Cancel Edit
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="card shadow-sm p-4">
        <h5 className="mb-3">
          My Saved Job Descriptions ({jobDescriptions.length})
        </h5>

        {loading ? (
          <p>Loading job descriptions...</p>
        ) : jobDescriptions.length === 0 ? (
          <p className="text-muted mb-0">
            No job descriptions saved yet.
          </p>
        ) : (
          <div className="row">
            {jobDescriptions.map((job) => (
              <div className="col-12 mb-3" key={job.id}>
                <div className="card border">
                  <div className="card-body">
                    <div className="d-flex justify-content-between flex-wrap gap-2">
                      <div>
                        <h5 className="card-title mb-1">
                          {job.title}
                        </h5>

                        <p className="text-muted mb-2">
                          {job.company}
                          {job.location ? ` | ${job.location}` : ""}
                        </p>
                      </div>

                      <div className="d-flex gap-2 align-items-start">
                        <button
                          type="button"
                          className="btn btn-sm btn-outline-primary"
                          onClick={() => handleEdit(job)}
                        >
                          Edit
                        </button>

                        <button
                          type="button"
                          className="btn btn-sm btn-outline-danger"
                          onClick={() => handleDelete(job)}
                        >
                          Delete
                        </button>
                      </div>
                    </div>

                    <p
                      className="card-text"
                      style={{ whiteSpace: "pre-wrap" }}
                    >
                      {job.description}
                    </p>

                    <small className="text-muted">
                      Added:{" "}
                      {job.createdAt
                        ? new Date(job.createdAt).toLocaleString()
                        : "-"}
                    </small>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

export default JobDescriptions;