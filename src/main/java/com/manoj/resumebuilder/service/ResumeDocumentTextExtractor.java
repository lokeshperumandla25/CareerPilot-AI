package com.manoj.resumebuilder.service;

import org.springframework.web.multipart.MultipartFile;

public interface ResumeDocumentTextExtractor {

    String extractText(MultipartFile file);
}