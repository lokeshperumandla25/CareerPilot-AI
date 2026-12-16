package com.manoj.resumebuilder.dto.response;

import com.manoj.resumebuilder.entity.UploadedResumeStatus;

import java.time.LocalDateTime;

public class UploadedResumeResponse {

    private Long id;
    private String originalFilename;
    private String contentType;
    private Long fileSize;
    private UploadedResumeStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public UploadedResumeResponse() {
    }

    public UploadedResumeResponse(
            Long id,
            String originalFilename,
            String contentType,
            Long fileSize,
            UploadedResumeStatus status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.id = id;
        this.originalFilename = originalFilename;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public String getContentType() {
        return contentType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public UploadedResumeStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
