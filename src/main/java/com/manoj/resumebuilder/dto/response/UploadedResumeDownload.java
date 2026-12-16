package com.manoj.resumebuilder.dto.response;

import org.springframework.core.io.Resource;

public class UploadedResumeDownload {

    private final Resource resource;
    private final String filename;
    private final String contentType;
    private final long fileSize;

    public UploadedResumeDownload(
            Resource resource,
            String filename,
            String contentType,
            long fileSize) {

        this.resource = resource;
        this.filename = filename;
        this.contentType = contentType;
        this.fileSize = fileSize;
    }

    public Resource getResource() {
        return resource;
    }

    public String getFilename() {
        return filename;
    }

    public String getContentType() {
        return contentType;
    }

    public long getFileSize() {
        return fileSize;
    }
}