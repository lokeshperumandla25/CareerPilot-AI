package com.resumebuilder.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumebuilder.dto.response.JobDescriptionResponse;
import com.resumebuilder.dto.response.ResumeMatchResponse;
import com.resumebuilder.exception.AIProviderException;
import com.resumebuilder.service.AIService;
import com.resumebuilder.service.JobDescriptionService;
import com.resumebuilder.service.ResumeMatchingService;
import com.resumebuilder.service.ResumeUploadService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ResumeMatchingServiceTest {

    private ResumeUploadService resumeUploadService;
    private JobDescriptionService jobDescriptionService;
    private AIService aiService;
    private ResumeMatchingService service;

    private static final String EMAIL = "test@example.com";
    private static final String RESUME_TEXT =
            "Java Spring Boot MySQL REST APIs";
    private static final String JOB_DESCRIPTION =
            "Looking for a Java backend developer";

    @BeforeEach
    void setUp() {

        resumeUploadService = mock(ResumeUploadService.class);
        jobDescriptionService = mock(JobDescriptionService.class);
        aiService = mock(AIService.class);

        service = new ResumeMatchingService(
                resumeUploadService,
                jobDescriptionService,
                aiService,
                new ObjectMapper()
        );

        when(resumeUploadService.getExtractedResumeText(1L, EMAIL))
                .thenReturn(RESUME_TEXT);

        when(jobDescriptionService.getJobDescription(2L, EMAIL))
                .thenReturn(new JobDescriptionResponse(
                        2L,
                        "Java Backend Developer",
                        "Example Company",
                        JOB_DESCRIPTION,
                        "Hyderabad",
                        null,
                        null
                ));
    }

    @Test
    void shouldReturnMatchingResponseForValidAiJson() {

        String aiJson = """
                {
                  "matchScore": 85,
                  "matchedSkills": ["Java", "Spring Boot"],
                  "missingSkills": ["Required: Kafka"],
                  "suggestions": ["Add Kafka experience if you have it."],
                  "summary": "The resume aligns well with the backend role."
                }
                """;

        when(aiService.matchResumeToJobDescription(
                anyString(), anyString()))
                .thenReturn(aiJson);

        ResumeMatchResponse result =
                service.matchResume(1L, 2L, EMAIL);

        assertNotNull(result);
        assertEquals(85, result.getMatchScore());
        assertEquals(
                2,
                result.getMatchedSkills().size()
        );
        assertTrue(result.getMatchedSkills().contains("Java"));
        assertEquals(
                "Required: Kafka",
                result.getMissingSkills().get(0)
        );
        assertEquals(
                "The resume aligns well with the backend role.",
                result.getSummary()
        );

        verify(resumeUploadService)
                .getExtractedResumeText(1L, EMAIL);

        verify(jobDescriptionService)
                .getJobDescription(2L, EMAIL);

        verify(aiService).matchResumeToJobDescription(
                eq(RESUME_TEXT),
                contains("Java Backend Developer")
        );
    }

    @Test
    void shouldParseJsonInsideMarkdownCodeFence() {

        String aiJson = """
                ```json
                {
                  "matchScore": 70,
                  "matchedSkills": ["Java"],
                  "missingSkills": [],
                  "suggestions": [],
                  "summary": "Some relevant backend experience."
                }
                ```
                """;

        when(aiService.matchResumeToJobDescription(
                anyString(), anyString()))
                .thenReturn(aiJson);

        ResumeMatchResponse result =
                service.matchResume(1L, 2L, EMAIL);

        assertEquals(70, result.getMatchScore());
        assertEquals(1, result.getMatchedSkills().size());
    }

    @Test
    void shouldRejectInvalidJson() {

        when(aiService.matchResumeToJobDescription(
                anyString(), anyString()))
                .thenReturn("This is not valid JSON");

        assertThrows(
                AIProviderException.class,
                () -> service.matchResume(1L, 2L, EMAIL)
        );
    }

    @Test
    void shouldRejectScoreAbove100() {

        String aiJson = """
                {
                  "matchScore": 120,
                  "matchedSkills": [],
                  "missingSkills": [],
                  "suggestions": [],
                  "summary": "Invalid score."
                }
                """;

        when(aiService.matchResumeToJobDescription(
                anyString(), anyString()))
                .thenReturn(aiJson);

        assertThrows(
                AIProviderException.class,
                () -> service.matchResume(1L, 2L, EMAIL)
        );
    }

    @Test
    void shouldRejectNegativeScore() {

        String aiJson = """
                {
                  "matchScore": -5,
                  "matchedSkills": [],
                  "missingSkills": [],
                  "suggestions": [],
                  "summary": "Invalid score."
                }
                """;

        when(aiService.matchResumeToJobDescription(
                anyString(), anyString()))
                .thenReturn(aiJson);

        assertThrows(
                AIProviderException.class,
                () -> service.matchResume(1L, 2L, EMAIL)
        );
    }

    @Test
    void shouldRejectMissingMatchedSkills() {

        String aiJson = """
                {
                  "matchScore": 75,
                  "missingSkills": [],
                  "suggestions": [],
                  "summary": "Missing required response field."
                }
                """;

        when(aiService.matchResumeToJobDescription(
                anyString(), anyString()))
                .thenReturn(aiJson);

        assertThrows(
                AIProviderException.class,
                () -> service.matchResume(1L, 2L, EMAIL)
        );
    }

    @Test
    void shouldRejectNonStringItemsInSkillsArray() {

        String aiJson = """
                {
                  "matchScore": 75,
                  "matchedSkills": ["Java", 123],
                  "missingSkills": [],
                  "suggestions": [],
                  "summary": "Invalid skill item."
                }
                """;

        when(aiService.matchResumeToJobDescription(
                anyString(), anyString()))
                .thenReturn(aiJson);

        assertThrows(
                AIProviderException.class,
                () -> service.matchResume(1L, 2L, EMAIL)
        );
    }

    @Test
    void shouldRejectBlankSummary() {

        String aiJson = """
                {
                  "matchScore": 75,
                  "matchedSkills": [],
                  "missingSkills": [],
                  "suggestions": [],
                  "summary": " "
                }
                """;

        when(aiService.matchResumeToJobDescription(
                anyString(), anyString()))
                .thenReturn(aiJson);

        assertThrows(
                AIProviderException.class,
                () -> service.matchResume(1L, 2L, EMAIL)
        );
    }

    @Test
    void shouldRejectEmptyAiResponse() {

        when(aiService.matchResumeToJobDescription(
                anyString(), anyString()))
                .thenReturn(" ");

        assertThrows(
                AIProviderException.class,
                () -> service.matchResume(1L, 2L, EMAIL)
        );
    }

    @Test
    void shouldRejectNonObjectJsonResponse() {

        when(aiService.matchResumeToJobDescription(
                anyString(), anyString()))
                .thenReturn("[]");

        assertThrows(
                AIProviderException.class,
                () -> service.matchResume(1L, 2L, EMAIL)
        );
    }

    @Test
    void shouldRejectTrailingContentAfterValidJson() {

        String aiJson = """
                {
                  "matchScore": 85,
                  "matchedSkills": [],
                  "missingSkills": [],
                  "suggestions": [],
                  "summary": "Valid response."
                }
                {"unexpected": "extra content"}
                """;

        when(aiService.matchResumeToJobDescription(
                anyString(), anyString()))
                .thenReturn(aiJson);

        assertThrows(
                AIProviderException.class,
                () -> service.matchResume(1L, 2L, EMAIL)
        );
    }}