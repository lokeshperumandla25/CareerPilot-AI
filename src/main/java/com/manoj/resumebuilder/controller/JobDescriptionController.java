package com.manoj.resumebuilder.controller;

import com.manoj.resumebuilder.dto.request.JobDescriptionRequest;
import com.manoj.resumebuilder.dto.response.JobDescriptionResponse;
import com.manoj.resumebuilder.service.JobDescriptionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/job-descriptions")
public class JobDescriptionController {

    private final JobDescriptionService service;

    public JobDescriptionController(JobDescriptionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<JobDescriptionResponse> createJobDescription(
            @Valid @RequestBody JobDescriptionRequest request,
            Authentication authentication) {

        JobDescriptionResponse response = service.createJobDescription(
                request, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<JobDescriptionResponse>> getJobDescriptions(
            Authentication authentication,
            @PageableDefault(size = 10, sort = "createdAt",
                    direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(
                service.getJobDescriptions(authentication.getName(), pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobDescriptionResponse> getJobDescription(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.getJobDescription(id, authentication.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobDescriptionResponse> updateJobDescription(
            @PathVariable Long id,
            @Valid @RequestBody JobDescriptionRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.updateJobDescription(id, request, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJobDescription(
            @PathVariable Long id,
            Authentication authentication) {

        service.deleteJobDescription(id, authentication.getName());

        return ResponseEntity.noContent().build();
    }
}
