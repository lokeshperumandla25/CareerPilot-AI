import api from "./api";

export const createJobDescription = (jobDescription) => {
  return api.post("/api/job-descriptions", jobDescription);
};

export const getJobDescriptions = (page = 0, size = 10) => {
  return api.get("/api/job-descriptions", {
    params: {
      page,
      size,
      sort: "createdAt,desc",
    },
  });
};

export const getJobDescriptionById = (id) => {
  return api.get(`/api/job-descriptions/${id}`);
};

export const updateJobDescription = (id, jobDescription) => {
  return api.put(`/api/job-descriptions/${id}`, jobDescription);
};

export const deleteJobDescription = (id) => {
  return api.delete(`/api/job-descriptions/${id}`);
};
