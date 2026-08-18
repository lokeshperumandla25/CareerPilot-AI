package com.manoj.resumebuilder.controller;

import com.manoj.resumebuilder.dto.request.AiTextRequest;
import com.manoj.resumebuilder.dto.request.ResumeRequest;
import com.manoj.resumebuilder.dto.response.AiResponse;
import com.manoj.resumebuilder.service.AIService;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
@RateLimiter(name = "ai")
public class AIController {

    private final AIService aiService;

    public AIController(AIService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/generate")
    public ResponseEntity<AiResponse> generateResume(
            @Valid @RequestBody ResumeRequest request) {

        String prompt = """
                You are a Senior Resume Writer and ATS Optimization Specialist.

                Create a professional, ATS-friendly resume using ONLY the information
                provided by the candidate.

                IMPORTANT RULES:
                - Do not invent companies, degrees, dates, achievements, skills, or experience.
                - Do not add fake information.
                - Improve wording professionally while preserving factual information.
                - Use concise, achievement-oriented bullet points where appropriate.
                - Keep the resume clean and professional.
                - Return ONLY Markdown.
                - Do not wrap the response in a code block.
                - Do not include explanations before or after the resume.

                Use exactly this structure:

                # CANDIDATE NAME

                Email | Phone

                ## PROFESSIONAL SUMMARY

                Write a concise professional summary based only on the supplied information.

                ## SKILLS

                - Skill
                - Skill
                - Skill

                ## EXPERIENCE

                ### Job Title — Company
                - Responsibility or achievement
                - Responsibility or achievement

                ## PROJECTS

                ### Project Name
                - Project description
                - Technologies and contributions

                ## EDUCATION

                ### Degree — Institution
                - Relevant details

                Candidate Information:

                Name:
                %s

                Email:
                %s

                Phone:
                %s

                Education:
                %s

                Skills:
                %s

                Experience:
                %s

                Projects:
                %s
                """.formatted(
                request.getName(),
                request.getEmail(),
                request.getPhone(),
                request.getEducation(),
                request.getSkills(),
                request.getExperience(),
                request.getProjects()
        );

        return ResponseEntity.ok(
                new AiResponse(
                        aiService.generateResume(prompt)
                )
        );
    }

    @PostMapping("/cover-letter")
    public ResponseEntity<AiResponse> generateCoverLetter(
            @Valid @RequestBody ResumeRequest request) {

        String prompt = """
                You are a professional career writer.

                Write a concise, professional, ATS-friendly one-page cover letter.

                IMPORTANT:
                - Use only the information provided.
                - Do not invent employers, qualifications, achievements, or experience.
                - Make the writing professional and natural.
                - Return ONLY the cover letter.
                - Do not add explanations.
                - Use normal paragraphs.
                - Do not use a code block.

                Candidate Name:
                %s

                Email:
                %s

                Phone:
                %s

                Education:
                %s

                Skills:
                %s

                Experience:
                %s

                Projects:
                %s
                """.formatted(
                request.getName(),
                request.getEmail(),
                request.getPhone(),
                request.getEducation(),
                request.getSkills(),
                request.getExperience(),
                request.getProjects()
        );

        return ResponseEntity.ok(
                new AiResponse(
                        aiService.generateCoverLetter(prompt)
                )
        );
    }

    @PostMapping("/analyze")
    public ResponseEntity<AiResponse> analyzeResume(
            @Valid @RequestBody AiTextRequest request) {

        return ResponseEntity.ok(
                new AiResponse(
                        aiService.calculateATSScore(
                                request.getContent()
                        )
                )
        );
    }

    @PostMapping("/improve")
    public ResponseEntity<AiResponse> improveResume(
            @Valid @RequestBody AiTextRequest request) {

        return ResponseEntity.ok(
                new AiResponse(
                        aiService.improveResume(
                                request.getContent()
                        )
                )
        );
    }
}