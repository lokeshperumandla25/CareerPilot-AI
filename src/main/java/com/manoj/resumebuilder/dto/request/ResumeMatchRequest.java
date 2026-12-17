package com.manoj.resumebuilder.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class ResumeMatchRequest {

    @NotNull(message = "Resume ID is required")
    @Positive(message = "Resume ID must be positive")
    private Long resumeId;

    @NotNull(message = "Job description ID is required")
    @Positive(message = "Job description ID must be positive")
    private Long jobDescriptionId;

    public ResumeMatchRequest() {
    }

    public Long getResumeId() {
        return resumeId;
    }

    public void setResumeId(Long resumeId) {
        this.resumeId = resumeId;
    }

    public Long getJobDescriptionId() {
        return jobDescriptionId;
    }

    public void setJobDescriptionId(Long jobDescriptionId) {
        this.jobDescriptionId = jobDescriptionId;
    }
}