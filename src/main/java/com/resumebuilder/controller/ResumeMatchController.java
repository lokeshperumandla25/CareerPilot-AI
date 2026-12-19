package com.resumebuilder.controller;

import com.resumebuilder.dto.request.ResumeMatchRequest;
import com.resumebuilder.dto.response.ResumeMatchResponse;
import com.resumebuilder.service.ResumeMatchingService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resume-matches")
public class ResumeMatchController {

    private final ResumeMatchingService resumeMatchingService;

    public ResumeMatchController(
            ResumeMatchingService resumeMatchingService) {
        this.resumeMatchingService = resumeMatchingService;
    }

    @PostMapping
    public ResponseEntity<ResumeMatchResponse> matchResume(
            @Valid @RequestBody ResumeMatchRequest request,
            Authentication authentication) {

        ResumeMatchResponse response =
                resumeMatchingService.matchResume(
                        request.getResumeId(),
                        request.getJobDescriptionId(),
                        authentication.getName());

        return ResponseEntity.ok(response);
    }
}