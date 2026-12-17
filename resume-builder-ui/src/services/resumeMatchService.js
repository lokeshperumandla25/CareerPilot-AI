import api from "./api";

export const matchResumeToJobDescription = (resumeId, jobDescriptionId) =>
  api.post("/api/resume-matches", {
    resumeId,
    jobDescriptionId,
  });
