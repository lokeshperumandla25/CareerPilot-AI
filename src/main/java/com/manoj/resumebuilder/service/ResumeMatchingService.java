package com.manoj.resumebuilder.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.manoj.resumebuilder.dto.response.JobDescriptionResponse;
import com.manoj.resumebuilder.dto.response.ResumeMatchResponse;
import com.manoj.resumebuilder.exception.AIProviderException;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ResumeMatchingService {

    private final ResumeUploadService resumeUploadService;
    private final JobDescriptionService jobDescriptionService;
    private final AIService aiService;
    private final ObjectMapper objectMapper;

    public ResumeMatchingService(
            ResumeUploadService resumeUploadService,
            JobDescriptionService jobDescriptionService,
            AIService aiService,
            ObjectMapper objectMapper) {

        this.resumeUploadService = resumeUploadService;
        this.jobDescriptionService = jobDescriptionService;
        this.aiService = aiService;
        this.objectMapper = objectMapper;
    }

    public ResumeMatchResponse matchResume(
            Long resumeId,
            Long jobDescriptionId,
            String email) {

        String resumeText =
                resumeUploadService.getExtractedResumeText(resumeId, email);

        JobDescriptionResponse jobDescription =
                jobDescriptionService.getJobDescription(
                        jobDescriptionId, email);

        String jobDescriptionText = """
                Job title: %s
                Company: %s
                Location: %s

                Job description:
                %s
                """.formatted(
                jobDescription.getTitle(),
                jobDescription.getCompany(),
                jobDescription.getLocation() == null
                        ? "Not specified"
                        : jobDescription.getLocation(),
                jobDescription.getDescription());

        String aiResponse = aiService.matchResumeToJobDescription(
                resumeText,
                jobDescriptionText);

        return parseAndValidateResponse(aiResponse);
    }

    private ResumeMatchResponse parseAndValidateResponse(String aiResponse) {

        if (aiResponse == null || aiResponse.isBlank()) {
            throw new AIProviderException(
                    "AI provider returned an empty matching response");
        }

        try {
            String json = removeMarkdownCodeFence(aiResponse);

            JsonNode root = objectMapper
                    .reader()
                    .with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                    .readTree(json);

            if (root == null || !root.isObject()) {
                throw new IllegalArgumentException(
                        "AI response must be a JSON object");
            }

            JsonNode scoreNode = root.get("matchScore");

            if (scoreNode == null
                    || !scoreNode.isIntegralNumber()
                    || !scoreNode.canConvertToInt()) {
                throw new IllegalArgumentException(
                        "AI response contains an invalid match score");
            }

            int score = scoreNode.intValue();

            if (score < 0 || score > 100) {
                throw new IllegalArgumentException(
                        "AI match score must be between 0 and 100");
            }

            List<String> matchedSkills =
                    readStringArray(root, "matchedSkills");

            List<String> missingSkills =
                    readStringArray(root, "missingSkills");

            List<String> suggestions =
                    readStringArray(root, "suggestions");

            JsonNode summaryNode = root.get("summary");

            if (summaryNode == null
                    || !summaryNode.isTextual()
                    || summaryNode.asText().isBlank()) {
                throw new IllegalArgumentException(
                        "AI response contains an invalid summary");
            }

            return new ResumeMatchResponse(
                    score,
                    matchedSkills,
                    missingSkills,
                    suggestions,
                    summaryNode.asText().trim());

        } catch (JsonProcessingException | IllegalArgumentException ex) {
            throw new AIProviderException(
                    "AI provider returned an invalid matching response", ex);
        }
    }

    private List<String> readStringArray(
            JsonNode root,
            String fieldName) {

        JsonNode arrayNode = root.get(fieldName);

        if (arrayNode == null || !arrayNode.isArray()) {
            throw new IllegalArgumentException(
                    "AI response contains an invalid " + fieldName);
        }

        List<String> values = new ArrayList<>();

        for (JsonNode item : arrayNode) {

            if (!item.isTextual() || item.asText().isBlank()) {
                throw new IllegalArgumentException(
                        "AI response contains an invalid item in " + fieldName);
            }

            values.add(item.asText().trim());
        }

        return values;
    }

    private String removeMarkdownCodeFence(String response) {

        String result = response.trim();

        if (result.startsWith("```")) {
            int firstNewLine = result.indexOf('\n');

            if (firstNewLine < 0) {
                throw new IllegalArgumentException(
                        "Invalid Markdown code fence in AI response");
            }

            result = result.substring(firstNewLine + 1).trim();

            if (!result.endsWith("```")) {
                throw new IllegalArgumentException(
                        "Unclosed Markdown code fence in AI response");
            }

            result = result.substring(0, result.length() - 3).trim();
        }

        return result;
    }
}