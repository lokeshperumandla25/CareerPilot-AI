package com.manoj.resumebuilder.service;

import com.manoj.resumebuilder.dto.request.ResumeRequest;
import com.manoj.resumebuilder.dto.response.ResumeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ResumeService {

    ResumeResponse saveResume(ResumeRequest request, String email);

    ResumeResponse getResumeById(Long id, String email);

    Page<ResumeResponse> getResumes(
            String keyword,
            String email,
            Pageable pageable
    );

    ResumeResponse updateResume(Long id, ResumeRequest request, String email);

    void deleteResume(Long id, String email);
}