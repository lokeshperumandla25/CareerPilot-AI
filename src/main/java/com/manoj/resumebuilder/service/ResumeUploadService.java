package com.manoj.resumebuilder.service;

import com.manoj.resumebuilder.dto.response.UploadedResumeResponse;
import com.manoj.resumebuilder.dto.response.UploadedResumeDownload;
import com.manoj.resumebuilder.entity.UploadedResume;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface ResumeUploadService {

    UploadedResume uploadResume(MultipartFile file, String email);

    Page<UploadedResumeResponse> getUploadedResumes(
            String email,
            Pageable pageable);

    UploadedResumeResponse getUploadedResume(Long id, String email);

    UploadedResumeDownload downloadUploadedResume(Long id, String email);

    String getExtractedResumeText(Long id, String email);

    void deleteUploadedResume(Long id, String email);
}