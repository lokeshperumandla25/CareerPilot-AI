import api from "./api";

export const generateResume = (resumeData) => {
  return api.post("/api/ai/generate", resumeData);
};

export const generateCoverLetter = (resumeData) => {
  return api.post("/api/ai/cover-letter", resumeData);
};

export const analyzeResume = (content) => {
  return api.post("/api/ai/analyze", {
    content,
  });
};

export const improveResume = (content) => {
  return api.post("/api/ai/improve", {
    content,
  });
};