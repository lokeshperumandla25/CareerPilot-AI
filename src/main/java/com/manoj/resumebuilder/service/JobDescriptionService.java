package com.manoj.resumebuilder.service;

import com.manoj.resumebuilder.dto.request.JobDescriptionRequest;
import com.manoj.resumebuilder.dto.response.JobDescriptionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface JobDescriptionService {

    JobDescriptionResponse createJobDescription(
            JobDescriptionRequest request, String email);

    JobDescriptionResponse getJobDescription(Long id, String email);

    Page<JobDescriptionResponse> getJobDescriptions(
            String email, Pageable pageable);

    JobDescriptionResponse updateJobDescription(
            Long id, JobDescriptionRequest request, String email);

    void deleteJobDescription(Long id, String email);
}
