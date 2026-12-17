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
	public ResponseEntity<AiResponse> generateResume(@Valid @RequestBody ResumeRequest request) {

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
				""".formatted(request.getName(), request.getEmail(), request.getPhone(), request.getEducation(),
				request.getSkills(), request.getExperience(), request.getProjects());

		return ResponseEntity.ok(new AiResponse(aiService.generateResume(prompt)));
	}

	@PostMapping("/cover-letter")
	public ResponseEntity<AiResponse> generateCoverLetter(@Valid @RequestBody ResumeRequest request) {

		String jobTitle = request.getJobTitle() == null || request.getJobTitle().isBlank() ? "Not specified"
				: request.getJobTitle();

		String companyName = request.getCompanyName() == null || request.getCompanyName().isBlank() ? "Not specified"
				: request.getCompanyName();

		String jobDescription = request.getJobDescription() == null || request.getJobDescription().isBlank()
				? "Not provided"
				: request.getJobDescription();

		String prompt = """
				You are an experienced professional career writer.

				Write a concise, professional, personalized cover letter
				tailored to the target job and company.

				IMPORTANT RULES:
				- Use only the candidate information provided.
				- Never invent qualifications, achievements, employers, or experience.
				- Connect the candidate's actual skills and projects to the job requirements.
				- If the candidate is a fresher, emphasize relevant education, skills, and projects.
				- Do not claim experience the candidate does not have.
				- Avoid generic statements and unnecessary repetition.
				- Use professional, natural language.
				- Keep the letter concise and suitable for one page.
				- Return ONLY the cover letter.
				- Do not include explanations or Markdown code blocks.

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

				Target Job Title:
				%s

				Target Company:
				%s

				Job Description:
				%s
				""".formatted(request.getName(), request.getEmail(), request.getPhone(), request.getEducation(),
				request.getSkills(), request.getExperience(),
				request.getProjects() == null ? "" : request.getProjects(), jobTitle, companyName, jobDescription);

		return ResponseEntity.ok(new AiResponse(aiService.generateCoverLetter(prompt)));
	}

	@PostMapping("/analyze")
	public ResponseEntity<AiResponse> analyzeResume(@Valid @RequestBody AiTextRequest request) {

		return ResponseEntity.ok(new AiResponse(aiService.calculateATSScore(request.getContent())));
	}

	@PostMapping("/improve")
	public ResponseEntity<AiResponse> improveResume(@Valid @RequestBody AiTextRequest request) {

		return ResponseEntity.ok(new AiResponse(aiService.improveResume(request.getContent())));
	}
}