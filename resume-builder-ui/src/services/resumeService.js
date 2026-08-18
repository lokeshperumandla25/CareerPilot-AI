import api from "./api";

export const getResumes = () => {
  return api.get("/api/resumes", {
    params: {
      page: 0,
      size: 10,
      sort: "id,asc",
    },
  });
};

export const getResumeById = (id) => {
  return api.get(`/api/resumes/${id}`);
};

export const createResume = (resumeData) => {
  return api.post("/api/resumes", resumeData);
};

export const updateResume = (id, resumeData) => {
  return api.put(`/api/resumes/${id}`, resumeData);
};

export const deleteResume = (id) => {
  return api.delete(`/api/resumes/${id}`);
};