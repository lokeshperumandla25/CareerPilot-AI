
package com.manoj.resumebuilder.service.impl;

import com.manoj.resumebuilder.entity.UploadedResume;

import com.manoj.resumebuilder.entity.UploadedResumeStatus;
import com.manoj.resumebuilder.entity.User;
import java.io.InputStream;
import com.manoj.resumebuilder.util.ResumeFileValidator;

import com.manoj.resumebuilder.exception.ResourceNotFoundException;

import com.manoj.resumebuilder.repository.UploadedResumeRepository;
import com.manoj.resumebuilder.repository.UserRepository;

import com.manoj.resumebuilder.service.ResumeDocumentTextExtractor;
import com.manoj.resumebuilder.service.ResumeUploadService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.manoj.resumebuilder.dto.response.UploadedResumeDownload;
import com.manoj.resumebuilder.dto.response.UploadedResumeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.core.io.FileSystemResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

@Service
public class ResumeUploadServiceImpl implements ResumeUploadService {

	private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    private final UserRepository userRepository;
    private final UploadedResumeRepository uploadedResumeRepository;
    private final ResumeDocumentTextExtractor textExtractor;
    private final Path uploadDirectory;

    public ResumeUploadServiceImpl(
            UserRepository userRepository,
            UploadedResumeRepository uploadedResumeRepository,
            ResumeDocumentTextExtractor textExtractor,
            @Value("${app.upload.dir:./uploads}") String uploadDirectory) {

        this.userRepository = userRepository;
        this.uploadedResumeRepository = uploadedResumeRepository;
        this.textExtractor = textExtractor;
        this.uploadDirectory = Paths.get(uploadDirectory)
                .toAbsolutePath()
                .normalize();
    }

    @Override
    @Transactional
    public UploadedResume uploadResume(MultipartFile file, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "File size must not exceed 5 MB");
        }

        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null || originalFilename.isBlank()) {
            throw new IllegalArgumentException("File name is required");
        }

        String extension = getExtension(originalFilename);

        if (!extension.equals("pdf") && !extension.equals("docx")) {
            throw new IllegalArgumentException(
                    "Only PDF and DOCX files are supported");
        }

        // Sanitize the original filename before processing.
        String sanitizedFilename = sanitizeFilename(originalFilename);

        // Validate the actual file structure before parsing.
        ResumeFileValidator.validate(file, extension);

        // Extract text only after validation succeeds.
        String extractedText = textExtractor.extractText(file);
        // Generate a server-controlled filename.
        String storageKey = UUID.randomUUID() + "." + extension;

        Path destination = uploadDirectory.resolve(storageKey).normalize();

        if (!destination.startsWith(uploadDirectory)) {
            throw new IllegalArgumentException("Invalid file path");
        }

        boolean fileStored = false;

        try {
            Files.createDirectories(uploadDirectory);

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destination);
                fileStored = true;
            }

            UploadedResume uploadedResume = new UploadedResume();

            uploadedResume.setUser(user);
            uploadedResume.setOriginalFilename(sanitizedFilename);
            uploadedResume.setStorageKey(storageKey);
            uploadedResume.setContentType(
                    extension.equals("pdf")
                            ? "application/pdf"
                            : "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
            uploadedResume.setFileSize(file.getSize());
            uploadedResume.setExtractedText(extractedText);
            uploadedResume.setStatus(UploadedResumeStatus.PARSED);

            return uploadedResumeRepository.save(uploadedResume);

        } catch (IOException | RuntimeException ex) {

            if (fileStored) {
                try {
                    Files.deleteIfExists(destination);
                } catch (IOException cleanupException) {
                    ex.addSuppressed(cleanupException);
                }
            }

            throw new IllegalStateException(
                    "Failed to upload resume", ex);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UploadedResumeResponse> getUploadedResumes(
            String email,
            Pageable pageable) {

        return uploadedResumeRepository
                .findAllByUserEmail(email, pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UploadedResumeResponse getUploadedResume(
            Long id,
            String email) {

        UploadedResume uploadedResume =
                uploadedResumeRepository
                        .findByIdAndUserEmail(id, email)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Uploaded resume not found"));

        return toResponse(uploadedResume);
    }

    @Override
    @Transactional(readOnly = true)
    public String getExtractedResumeText(Long id, String email) {

        UploadedResume uploadedResume =
                uploadedResumeRepository
                        .findByIdAndUserEmail(id, email)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Uploaded resume not found"));

        if (uploadedResume.getStatus() != UploadedResumeStatus.PARSED) {
            throw new IllegalStateException(
                    "Resume has not been parsed successfully");
        }

        String extractedText = uploadedResume.getExtractedText();

        if (extractedText == null || extractedText.isBlank()) {
            throw new IllegalStateException(
                    "Extracted resume text is unavailable");
        }

        return extractedText;
    }
    private UploadedResumeResponse toResponse(
            UploadedResume uploadedResume) {

        return new UploadedResumeResponse(
                uploadedResume.getId(),
                uploadedResume.getOriginalFilename(),
                uploadedResume.getContentType(),
                uploadedResume.getFileSize(),
                uploadedResume.getStatus(),
                uploadedResume.getCreatedAt(),
                uploadedResume.getUpdatedAt());
    }

    private String getExtension(String filename) {

        int lastDot = filename.lastIndexOf('.');

        if (lastDot < 0 || lastDot == filename.length() - 1) {
            throw new IllegalArgumentException("File extension is required");
        }

        return filename.substring(lastDot + 1)
                .toLowerCase(Locale.ROOT);
    }

    private String sanitizeFilename(String filename) {

        // Handle both Windows and Linux path separators.
        String sanitized = filename.replace('\\', '/');

        // Keep only the filename, not its directory path.
        sanitized = sanitized.substring(
                sanitized.lastIndexOf('/') + 1);

        // Remove control characters.
        sanitized = sanitized.replaceAll("[\\p{Cntrl}]", "");

        sanitized = sanitized.trim();

        if (sanitized.isBlank()) {
            throw new IllegalArgumentException("Invalid filename");
        }

        if (sanitized.length() > 255) {
            throw new IllegalArgumentException(
                    "Filename must not exceed 255 characters");
        }

        return sanitized;
    }

    @Override
    @Transactional(readOnly = true)
    public UploadedResumeDownload downloadUploadedResume(
            Long id,
            String email) {

        UploadedResume uploadedResume =
                uploadedResumeRepository
                        .findByIdAndUserEmail(id, email)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Uploaded resume not found"));

        Path filePath = uploadDirectory
                .resolve(uploadedResume.getStorageKey())
                .normalize();

        if (!filePath.startsWith(uploadDirectory)) {
            throw new IllegalStateException("Invalid file path");
        }

        if (!Files.exists(filePath)
                || !Files.isRegularFile(filePath)
                || !Files.isReadable(filePath)) {

            throw new ResourceNotFoundException(
                    "Uploaded resume file not found");
        }

        return new UploadedResumeDownload(
                new FileSystemResource(filePath),
                uploadedResume.getOriginalFilename(),
                uploadedResume.getContentType(),
                uploadedResume.getFileSize());
    }

    @Override
    @Transactional
    public void deleteUploadedResume(Long id, String email) {

        UploadedResume uploadedResume =
                uploadedResumeRepository
                        .findByIdAndUserEmail(id, email)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Uploaded resume not found"));

        Path filePath = uploadDirectory
                .resolve(uploadedResume.getStorageKey())
                .normalize();

        if (!filePath.startsWith(uploadDirectory)) {
            throw new IllegalStateException("Invalid file path");
        }

        try {
            Files.deleteIfExists(filePath);
        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Failed to delete uploaded resume file", ex);
        }

        uploadedResumeRepository.delete(uploadedResume);
    }
}
