import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import ReactMarkdown from "react-markdown";

import api from "../services/api";

import {
  generateResume as generateResumeApi,
  generateCoverLetter as generateCoverLetterApi,
  analyzeResume as analyzeResumeApi,
  improveResume as improveResumeApi,
} from "../services/aiService";

function ResumeBuilder() {
  const navigate = useNavigate();

  // =========================
  // FORM STATE
  // =========================

  const [form, setForm] = useState({
  name: "",
  email: "",
  phone: "",
  education: "",
  skills: "",
  experience: "",
  projects: "",
  jobTitle: "",
  companyName: "",
  jobDescription: "",
});



  const [resume, setResume] = useState("");
  const [analysis, setAnalysis] = useState("");
  const [coverLetter, setCoverLetter] = useState("");
  const [loading, setLoading] = useState(false);

  // =========================
  // HANDLE FORM INPUT
  // =========================

  const handleChange = (e) => {
    const { name, value } = e.target;

    setForm((previousForm) => ({
      ...previousForm,
      [name]: value,
    }));
  };

  // =========================
  // CLEAR FORM
  // =========================

 const clearForm = () => {
  setForm({
    name: "",
    email: "",
    phone: "",
    education: "",
    skills: "",
    experience: "",
    projects: "",
    jobTitle: "",
    companyName: "",
    jobDescription: "",
  });

  setResume("");
  setAnalysis("");
  setCoverLetter("");
};
  // =========================
  // GENERATE RESUME
  // =========================

  const generateResume = async () => {
    setLoading(true);

    try {
      const response = await generateResumeApi(form);

      console.log("Generate Resume Response:", response.data);

      if (response.data && response.data.content) {
        setResume(response.data.content);
      } else {
        console.error("Unexpected API response:", response.data);
        alert("Resume was generated, but no content was returned.");
      }
    } catch (error) {
      console.error("Resume generation error:", error);

      alert(
        error.response?.data?.message ||
          "Error generating resume. Please check your backend."
      );
    } finally {
      setLoading(false);
    }
  };

  // =========================
  // ANALYZE RESUME
  // =========================

  const analyzeResume = async () => {
    if (!resume) {
      alert("Please generate a resume first.");
      return;
    }

    setLoading(true);

    try {
      const response = await analyzeResumeApi(resume);

      console.log("ATS Analysis Response:", response.data);

      if (response.data && response.data.content) {
        setAnalysis(response.data.content);
      } else {
        alert("No ATS analysis was returned.");
      }
    } catch (error) {
      console.error("Resume analysis error:", error);

      alert(
        error.response?.data?.message ||
          "Error analyzing resume."
      );
    } finally {
      setLoading(false);
    }
  };


  // =========================
  // IMPROVE RESUME
  // =========================

  const improveResume = async () => {
    if (!resume || !resume.trim()) {
      alert("Please generate a resume first.");
      return;
    }

    setLoading(true);

    try {
      const response = await improveResumeApi(resume);

      if (response.data && response.data.content) {
        setResume(response.data.content);
        setAnalysis("");
        alert("Resume improved successfully!");
      } else {
        alert("No improved resume content was returned.");
      }
    } catch (error) {
      console.error("Resume improvement error:", error);

      alert(
        error.response?.data?.message ||
          "Error improving resume. Please try again."
      );
    } finally {
      setLoading(false);
    }
  };


  // =========================
  // GENERATE COVER LETTER
  // =========================

 const generateCoverLetter = async () => {
  const requiredFields = [
    "name",
    "email",
    "phone",
    "education",
    "skills",
    "experience",
  ];

  const missingFields = requiredFields.filter(
    (field) => !form[field] || !form[field].trim()
  );

  if (missingFields.length > 0) {
    alert(
      "Please complete these candidate fields: " +
      missingFields.join(", ")
    );
    return;
  }

  if (
    !form.jobTitle.trim() &&
    !form.companyName.trim() &&
    !form.jobDescription.trim()
  ) {
    alert("Please provide at least a target job title, company name, or job description.");
    return;
  }

  setLoading(true);

  try {
    const response = await generateCoverLetterApi(form);

    console.log("Cover Letter Response:", response.data);

    if (response.data && response.data.content) {
      setCoverLetter(response.data.content);
    } else {
      alert("No cover letter was returned.");
    }
  } catch (error) {
    console.error("Cover letter error:", error);

    alert(
      error.response?.data?.message ||
        "Error generating cover letter."
    );
  } finally {
    setLoading(false);
  }
};

  // =========================
  // SAVE RESUME
  // =========================

  const saveResume = async () => {
    if (!resume) {
      alert("Please generate a resume first.");
      return;
    }

    try {
      await api.post("/api/resumes", {
        name: form.name,
        email: form.email,
        phone: form.phone,
        education: form.education,
        skills: form.skills,
        experience: form.experience,
        projects: form.projects,
        generatedResume: resume,
      });

      alert("Resume saved successfully!");
    } catch (error) {
      console.error("Save resume error:", error);

      alert(
        error.response?.data?.message ||
          "Failed to save resume."
      );
    }
  };

  // =========================
  // DOWNLOAD PDF
  // =========================

  const downloadPdf = async () => {
    if (!resume) {
      alert("Please generate a resume first.");
      return;
    }

    setLoading(true);

    try {
      const response = await api.post(
        "/pdf/download",
        {
          content: resume,
        },
        {
          responseType: "blob",
        }
      );

      const url = window.URL.createObjectURL(response.data);

      const link = document.createElement("a");

      link.href = url;
      link.setAttribute("download", "resume.pdf");

      document.body.appendChild(link);

      link.click();

      link.remove();

      window.URL.revokeObjectURL(url);
    } catch (error) {
      console.error("PDF download error:", error);

      alert(
        error.response?.data?.message ||
          "Error downloading PDF."
      );
    } finally {
      setLoading(false);
    }
  };

  // =========================
  // LOGOUT
  // =========================

  const logout = () => {
    localStorage.removeItem("token");
    window.location.href = "/login";
  };

  // =========================
  // MARKDOWN COMPONENTS
  // =========================

  const markdownComponents = {
    h1: ({ children }) => (
      <h1 className="resume-name">
        {children}
      </h1>
    ),

    h2: ({ children }) => (
      <h2 className="resume-section">
        {children}
      </h2>
    ),

    h3: ({ children }) => (
      <h3 className="resume-subsection">
        {children}
      </h3>
    ),

    p: ({ children }) => (
      <p className="resume-paragraph">
        {children}
      </p>
    ),

    ul: ({ children }) => (
      <ul className="resume-list">
        {children}
      </ul>
    ),

    ol: ({ children }) => (
      <ol className="resume-list">
        {children}
      </ol>
    ),

    li: ({ children }) => (
      <li>
        {children}
      </li>
    ),

    strong: ({ children }) => (
      <strong>
        {children}
      </strong>
    ),

    a: ({ children, href }) => (
      <a
        href={href}
        target="_blank"
        rel="noreferrer"
      >
        {children}
      </a>
    ),
  };

  // =========================
  // PAGE
  // =========================

  return (
    <div className="container py-5">

      {/* =====================================
          MAIN CARD
      ===================================== */}

      <div className="card shadow-lg border-0 p-4">

        {/* =====================================
            HEADER
        ===================================== */}

        <div className="text-center mb-4">

          <h1 className="text-primary fw-bold">
            🤖 AI Resume Builder
          </h1>

          <p className="text-secondary">
            Generate AI-powered resumes, ATS analysis,
            cover letters and PDF downloads.
          </p>

        </div>

        {/* =====================================
            FORM
        ===================================== */}

        <div className="row">

          {/* NAME */}

          <div className="col-md-6 mb-3">

            <label className="form-label fw-semibold">
              Name
            </label>

            <input
              type="text"
              name="name"
              className="form-control"
              placeholder="Enter your name"
              value={form.name}
              onChange={handleChange}
            />

          </div>

          {/* EMAIL */}

          <div className="col-md-6 mb-3">

            <label className="form-label fw-semibold">
              Email
            </label>

            <input
              type="email"
              name="email"
              className="form-control"
              placeholder="Enter your email"
              value={form.email}
              onChange={handleChange}
            />

          </div>

          {/* PHONE */}

          <div className="col-md-6 mb-3">

            <label className="form-label fw-semibold">
              Phone
            </label>

            <input
              type="text"
              name="phone"
              className="form-control"
              placeholder="Enter your phone number"
              value={form.phone}
              onChange={handleChange}
            />

          </div>

          {/* EDUCATION */}

          <div className="col-12 mb-3">

            <label className="form-label fw-semibold">
              Education
            </label>

            <textarea
              name="education"
              className="form-control"
              rows="3"
              placeholder="Example: B.Tech in Computer Science, XYZ University, 2024"
              value={form.education}
              onChange={handleChange}
            />

          </div>

          {/* SKILLS */}

          <div className="col-12 mb-3">

            <label className="form-label fw-semibold">
              Skills
            </label>

            <textarea
              name="skills"
              className="form-control"
              rows="3"
              placeholder="Example: Java, Spring Boot, React, MySQL, Git"
              value={form.skills}
              onChange={handleChange}
            />

          </div>

          {/* EXPERIENCE */}

          <div className="col-12 mb-3">

            <label className="form-label fw-semibold">
              Experience
            </label>

            <textarea
              name="experience"
              className="form-control"
              rows="4"
              placeholder="Describe your professional experience"
              value={form.experience}
              onChange={handleChange}
            />
          </div>

          {/* PROJECTS */}
            <div className="col-12 mb-4">

            <label className="form-label fw-semibold">
              Projects
            </label>

            <textarea
              name="projects"
              className="form-control"
              rows="4"
              placeholder="Describe your projects"
              value={form.projects}
              onChange={handleChange}
            />

          </div>

          {/* TARGET JOB DETAILS */}

          <div className="col-12 mt-3 mb-3">
            <hr />
            <h4 className="text-primary fw-bold">
              Target Job Details
            </h4>
            <p className="text-muted">
              Provide the job details to generate a tailored cover letter.
            </p>
          </div>

          <div className="col-md-6 mb-3">
            <label className="form-label fw-semibold">
              Target Job Title
            </label>
            <input
              type="text"
              name="jobTitle"
              className="form-control"
              placeholder="Example: Junior Java Developer"
              value={form.jobTitle}
              onChange={handleChange}
            />
          </div>

          <div className="col-md-6 mb-3">
            <label className="form-label fw-semibold">
              Company Name
            </label>
            <input
              type="text"
              name="companyName"
              className="form-control"
              placeholder="Example: Infosys"
              value={form.companyName}
              onChange={handleChange}
            />
          </div>

          <div className="col-12 mb-4">
            <label className="form-label fw-semibold">
              Job Description
            </label>
            <textarea
              name="jobDescription"
              className="form-control"
              rows="5"
              placeholder="Paste the job description here..."
              value={form.jobDescription}
              onChange={handleChange}
            />
          </div>

        </div>

        {/* =====================================
            NAVIGATION BUTTONS
        ===================================== */}

        <div className="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-2">

          <div className="d-flex gap-2 flex-wrap">

            <button
              className="btn btn-dark"
              onClick={() => navigate("/dashboard")}
            >
              Dashboard
            </button>

            <button
              className="btn btn-success"
              onClick={() => navigate("/resumes")}
            >
              My Resumes
            </button>

            <button
              className="btn btn-info"
              onClick={() => navigate("/history")}
            >
              History
            </button>

          </div>

          <button
            className="btn btn-danger"
            onClick={logout}
          >
            <i className="bi bi-box-arrow-right me-2"></i>
            Logout
          </button>

        </div>

        <hr />

        {/* =====================================
            ACTION BUTTONS
        ===================================== */}

        <div className="d-flex flex-wrap gap-2 mb-4">

          <button
            className="btn btn-primary"
            onClick={generateResume}
            disabled={loading}
          >
            <i className="bi bi-file-earmark-text me-2"></i>

            {loading
              ? "Generating..."
              : "Generate Resume"}
          </button>

          <button
            className="btn btn-success"
            onClick={analyzeResume}
            disabled={loading}
          >
            <i className="bi bi-bar-chart-line me-2"></i>

            {loading
              ? "Analyzing..."
              : "Analyze Resume"}
          </button>


        <button
          className="btn btn-primary"
          onClick={improveResume}
          disabled={loading || !resume}
        >
        <i className="bi bi-magic me-2"></i>
          {loading ? "Processing..." : "Improve Resume"}
        </button>


          <button
            className="btn btn-warning"
            onClick={generateCoverLetter}
            disabled={loading}
          >
            <i className="bi bi-envelope-paper me-2"></i>

            {loading
              ? "Generating..."
              : "Cover Letter"}
          </button>

          <button
            className="btn btn-info"
            onClick={saveResume}
            disabled={loading}
          >
            <i className="bi bi-save me-2"></i>

            Save Resume
          </button>

          <button
            className="btn btn-danger"
            onClick={downloadPdf}
            disabled={loading}
          >
            <i className="bi bi-download me-2"></i>

            Download PDF
          </button>

          <button
            className="btn btn-secondary"
            onClick={clearForm}
            disabled={loading}
          >
            <i className="bi bi-arrow-clockwise me-2"></i>

            Clear
          </button>

        </div>

        {/* =====================================
            GENERATED RESUME
        ===================================== */}

        <div className="card mb-4 border-0 shadow-sm">

          <div className="card-header bg-primary text-white fw-bold">
            Generated Resume
          </div>

          <div className="card-body bg-light">

            {resume ? (

              <div className="resume-paper">

                <ReactMarkdown
                  components={markdownComponents}
                >
                  {resume}
                </ReactMarkdown>

              </div>

            ) : (

              <div className="text-center text-muted py-5">

                <i className="bi bi-file-earmark-text fs-1"></i>

                <p className="mt-3 mb-0">
                  Your formatted resume will appear here.
                </p>

              </div>

            )}

          </div>

        </div>

        {/* =====================================
            ATS ANALYSIS
        ===================================== */}

        <div className="card mb-4 border-0 shadow-sm">

          <div className="card-header bg-success text-white fw-bold">
            ATS Analysis
          </div>

          <div className="card-body">

            {analysis ? (

              <div className="analysis-container">

                <ReactMarkdown
                  components={markdownComponents}
                >
                  {analysis}
                </ReactMarkdown>

              </div>

            ) : (

              <div className="text-center text-muted py-4">

                <i className="bi bi-bar-chart-line fs-2"></i>

                <p className="mt-2 mb-0">
                  ATS analysis will appear here after analysis.
                </p>

              </div>

            )}

          </div>

        </div>

        {/* =====================================
            COVER LETTER
        ===================================== */}

        <div className="card border-0 shadow-sm">

          <div className="card-header bg-warning fw-bold">
            Cover Letter
          </div>

          <div className="card-body">

            {coverLetter ? (

              <div className="cover-letter-container">

                <ReactMarkdown
                  components={markdownComponents}
                >
                  {coverLetter}
                </ReactMarkdown>

              </div>

            ) : (

              <div className="text-center text-muted py-4">

                <i className="bi bi-envelope-paper fs-2"></i>

                <p className="mt-2 mb-0">
                  Your cover letter will appear here.
                </p>

              </div>

            )}

          </div>

        </div>

      </div>

    </div>
  );
}

export default ResumeBuilder;