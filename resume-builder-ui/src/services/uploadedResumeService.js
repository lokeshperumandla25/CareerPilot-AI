import api from "./api";

export const uploadResume = (file) => {
  const formData = new FormData();
  formData.append("file", file);

  return api.post("/api/uploaded-resumes", formData);
};

export const getUploadedResumes = (page = 0, size = 10) => {
  return api.get("/api/uploaded-resumes", {
    params: {
      page,
      size,
      sort: "id,desc",
    },
  });
};

export const getUploadedResumeById = (id) => {
  return api.get(`/api/uploaded-resumes/${id}`);
};

export const downloadUploadedResume = (id) => {
  return api.get(`/api/uploaded-resumes/${id}/download`, {
    responseType: "blob",
  });
};

export const deleteUploadedResume = (id) => {
  return api.delete(`/api/uploaded-resumes/${id}`);
};
