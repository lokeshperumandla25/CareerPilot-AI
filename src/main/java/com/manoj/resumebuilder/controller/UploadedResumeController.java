
package com.manoj.resumebuilder.controller;

import com.manoj.resumebuilder.dto.response.UploadedResumeDownload;
import com.manoj.resumebuilder.dto.response.UploadedResumeResponse;
import com.manoj.resumebuilder.service.ResumeUploadService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springdoc.core.annotations.ParameterObject;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/uploaded-resumes")
public class UploadedResumeController {

    private final ResumeUploadService service;

    public UploadedResumeController(ResumeUploadService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UploadedResumeResponse> uploadResume(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        var uploadedResume = service.uploadResume(
                file,
                authentication.getName()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new UploadedResumeResponse(
                        uploadedResume.getId(),
                        uploadedResume.getOriginalFilename(),
                        uploadedResume.getContentType(),
                        uploadedResume.getFileSize(),
                        uploadedResume.getStatus(),
                        uploadedResume.getCreatedAt(),
                        uploadedResume.getUpdatedAt()
                ));
    }

    @GetMapping
    public ResponseEntity<Page<UploadedResumeResponse>> getUploadedResumes(
            @ParameterObject
            @PageableDefault(
                    size = 10,
                    sort = "id",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.getUploadedResumes(
                        authentication.getName(),
                        pageable
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<UploadedResumeResponse> getUploadedResume(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.getUploadedResume(
                        id,
                        authentication.getName()
                )
        );
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadUploadedResume(
            @PathVariable Long id,
            Authentication authentication) {

        UploadedResumeDownload download =
                service.downloadUploadedResume(
                        id,
                        authentication.getName()
                );

        ContentDisposition contentDisposition =
                ContentDisposition.attachment()
                        .filename(
                                download.getFilename(),
                                StandardCharsets.UTF_8
                        )
                        .build();

        return ResponseEntity.ok()
                .contentType(
                        MediaType.parseMediaType(download.getContentType())
                )
                .contentLength(download.getFileSize())
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        contentDisposition.toString()
                )
                .body(download.getResource());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUploadedResume(
            @PathVariable Long id,
            Authentication authentication) {

        service.deleteUploadedResume(
                id,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }
}
