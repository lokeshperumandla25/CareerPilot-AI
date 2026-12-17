
package com.manoj.resumebuilder.integration;

import com.manoj.resumebuilder.dto.response.UploadedResumeResponse;
import com.manoj.resumebuilder.dto.request.JobDescriptionRequest;
import com.manoj.resumebuilder.dto.response.JobDescriptionResponse;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import com.manoj.resumebuilder.ResumeBuilderApplication;
import com.manoj.resumebuilder.dto.request.LoginRequest;
import com.manoj.resumebuilder.dto.request.RegisterRequest;
import com.manoj.resumebuilder.dto.request.ResumeRequest;
import com.manoj.resumebuilder.dto.response.AuthResponse;
import com.manoj.resumebuilder.dto.response.ResumeResponse;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.*;

import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(
        classes = ResumeBuilderApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "jwt.secret=CareerPilotIntegrationTestSecretKey1234567890",
                "jwt.expiration=3600000"
        }
)
class ResumeIntegrationTest {

    @Container
    @ServiceConnection
    static MySQLContainer<?> mysql =
            new MySQLContainer<>("mysql:8.0")
                    .withDatabaseName("ai_resume_builder")
                    .withUsername("root")
                    .withPassword("testpassword");

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void shouldEnforceResumeOwnership() {

        String baseUrl = "http://localhost:" + port;

        // Register and authenticate User A
        String tokenA = registerAndLogin(
                "usera@example.com",
                "User A"
        );

        // Register and authenticate User B
        String tokenB = registerAndLogin(
                "userb@example.com",
                "User B"
        );

        // User A creates a resume
        HttpEntity<ResumeRequest> createRequest =
                new HttpEntity<>(createResumeRequest(), headers(tokenA));

        ResponseEntity<ResumeResponse> createResponse =
                restTemplate.postForEntity(
                        baseUrl + "/api/resumes",
                        createRequest,
                        ResumeResponse.class
                );

        assertEquals(
                HttpStatus.CREATED,
                createResponse.getStatusCode(),
                "User A should be able to create a resume"
        );

        assertNotNull(createResponse.getBody());

        Long resumeId = createResponse.getBody().getId();
        assertNotNull(resumeId);

        String resumeUrl = baseUrl + "/api/resumes/" + resumeId;

        // User A can retrieve their own resume
        ResponseEntity<ResumeResponse> ownerResponse =
                restTemplate.exchange(
                        resumeUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(headers(tokenA)),
                        ResumeResponse.class
                );

        assertEquals(HttpStatus.OK, ownerResponse.getStatusCode());

        // User B cannot retrieve User A's resume
        ResponseEntity<String> otherUserGetResponse =
                restTemplate.exchange(
                        resumeUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(headers(tokenB)),
                        String.class
                );

        assertEquals(HttpStatus.NOT_FOUND, otherUserGetResponse.getStatusCode());

        // User B cannot update User A's resume
        HttpEntity<ResumeRequest> updateRequest =
                new HttpEntity<>(createResumeRequest(), headers(tokenB));

        ResponseEntity<String> updateResponse =
                restTemplate.exchange(
                        resumeUrl,
                        HttpMethod.PUT,
                        updateRequest,
                        String.class
                );

        assertEquals(HttpStatus.NOT_FOUND, updateResponse.getStatusCode());

        // User B cannot delete User A's resume
        ResponseEntity<String> deleteResponse =
                restTemplate.exchange(
                        resumeUrl,
                        HttpMethod.DELETE,
                        new HttpEntity<>(headers(tokenB)),
                        String.class
                );

        assertEquals(HttpStatus.NOT_FOUND, deleteResponse.getStatusCode());

        // Confirm User A's resume still exists after User B's attempts
        ResponseEntity<ResumeResponse> finalOwnerResponse =
                restTemplate.exchange(
                        resumeUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(headers(tokenA)),
                        ResumeResponse.class
                );

        assertEquals(HttpStatus.OK, finalOwnerResponse.getStatusCode());
        assertEquals(resumeId, finalOwnerResponse.getBody().getId());
    }

    @Test
    void shouldHandleUploadedResumeLifecycleAndEnforceOwnership()
            throws IOException {

        String baseUrl = "http://localhost:" + port
                + "/api/uploaded-resumes";

        String tokenA = registerAndLogin(
                "uploadusera@example.com",
                "Upload User A"
        );

        String tokenB = registerAndLogin(
                "uploaduserb@example.com",
                "Upload User B"
        );

        // Generate a valid PDF
        byte[] pdfBytes;

        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            document.addPage(new PDPage());

            try (PDPageContentStream content =
                         new PDPageContentStream(document,
                                 document.getPage(0))) {

                content.beginText();
                content.setFont(
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA),
                        12
                );
                content.newLineAtOffset(50, 700);
                content.showText("Java Spring Boot MySQL");
                content.endText();
            }

            document.save(output);
            pdfBytes = output.toByteArray();
        }

     // Requests without JWT must be rejected
        ResponseEntity<String> unauthenticatedResponse =
                restTemplate.getForEntity(
                        baseUrl,
                        String.class
                );

        assertTrue(
                unauthenticatedResponse.getStatusCode() == HttpStatus.UNAUTHORIZED
                        || unauthenticatedResponse.getStatusCode() == HttpStatus.FORBIDDEN,
                "Unauthenticated requests must be rejected"
        );

        // Upload as User A
        HttpHeaders uploadHeaders = new HttpHeaders();
        uploadHeaders.setBearerAuth(tokenA);
        uploadHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        body.add("file", new ByteArrayResource(pdfBytes) {
            @Override
            public String getFilename() {
                return "integration-resume.pdf";
            }
        });

        ResponseEntity<UploadedResumeResponse> uploadResponse =
                restTemplate.postForEntity(
                        baseUrl,
                        new HttpEntity<>(body, uploadHeaders),
                        UploadedResumeResponse.class
                );

        assertEquals(HttpStatus.CREATED, uploadResponse.getStatusCode());
        assertNotNull(uploadResponse.getBody());

        Long resumeId = uploadResponse.getBody().getId();
        assertNotNull(resumeId);

        String resumeUrl = baseUrl + "/" + resumeId;

        // User A can retrieve metadata
        ResponseEntity<UploadedResumeResponse> metadataResponse =
                restTemplate.exchange(
                        resumeUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(headers(tokenA)),
                        UploadedResumeResponse.class
                );

        assertEquals(HttpStatus.OK, metadataResponse.getStatusCode());
        assertEquals(
                "integration-resume.pdf",
                metadataResponse.getBody().getOriginalFilename()
        );

     // User A can list their uploaded resumes
        ResponseEntity<String> listResponse =
                restTemplate.exchange(
                        baseUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(headers(tokenA)),
                        String.class
                );

        assertEquals(HttpStatus.OK, listResponse.getStatusCode());
        assertNotNull(listResponse.getBody());
        assertTrue(listResponse.getBody().contains("integration-resume.pdf"));

        // User B cannot see User A's uploaded resume
        ResponseEntity<String> userBListResponse =
                restTemplate.exchange(
                        baseUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(headers(tokenB)),
                        String.class
                );

        assertEquals(HttpStatus.OK, userBListResponse.getStatusCode());
        assertFalse(userBListResponse.getBody().contains("integration-resume.pdf"));

        // User A can download the PDF
        ResponseEntity<byte[]> downloadResponse =
                restTemplate.exchange(
                        resumeUrl + "/download",
                        HttpMethod.GET,
                        new HttpEntity<>(headers(tokenA)),
                        byte[].class
                );

        assertEquals(HttpStatus.OK, downloadResponse.getStatusCode());
        assertArrayEquals(pdfBytes, downloadResponse.getBody());

        assertTrue(
                downloadResponse.getHeaders()
                        .getFirst(HttpHeaders.CONTENT_DISPOSITION)
                        .contains("integration-resume.pdf")
        );

        // User B cannot download User A's resume
        ResponseEntity<String> unauthorizedDownload =
                restTemplate.exchange(
                        resumeUrl + "/download",
                        HttpMethod.GET,
                        new HttpEntity<>(headers(tokenB)),
                        String.class
                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                unauthorizedDownload.getStatusCode()
        );

        // User B cannot delete User A's resume
        ResponseEntity<String> unauthorizedDelete =
                restTemplate.exchange(
                        resumeUrl,
                        HttpMethod.DELETE,
                        new HttpEntity<>(headers(tokenB)),
                        String.class
                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                unauthorizedDelete.getStatusCode()
        );

        // User A can delete their own resume
        ResponseEntity<Void> deleteResponse =
                restTemplate.exchange(
                        resumeUrl,
                        HttpMethod.DELETE,
                        new HttpEntity<>(headers(tokenA)),
                        Void.class
                );

        assertEquals(HttpStatus.NO_CONTENT, deleteResponse.getStatusCode());

        // Confirm the deleted resume is no longer accessible
        ResponseEntity<String> finalResponse =
                restTemplate.exchange(
                        resumeUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(headers(tokenA)),
                        String.class
                );

        assertEquals(HttpStatus.NOT_FOUND, finalResponse.getStatusCode());
    }

    @Test
    void shouldHandleJobDescriptionCrudAndEnforceOwnership() {

        String baseUrl = "http://localhost:" + port
                + "/api/job-descriptions";

        String tokenA = registerAndLogin(
                "jda@example.com",
                "Job Description User A"
        );

        String tokenB = registerAndLogin(
                "jdb@example.com",
                "Job Description User B"
        );

        // User A creates a job description
        ResponseEntity<JobDescriptionResponse> createResponse =
                restTemplate.postForEntity(
                        baseUrl,
                        new HttpEntity<>(createJobDescriptionRequest(), headers(tokenA)),
                        JobDescriptionResponse.class
                );

        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());
        assertNotNull(createResponse.getBody());

        Long jobDescriptionId = createResponse.getBody().getId();
        assertNotNull(jobDescriptionId);

        String resourceUrl = baseUrl + "/" + jobDescriptionId;

        // User A can retrieve their job description
        ResponseEntity<JobDescriptionResponse> getResponse =
                restTemplate.exchange(
                        resourceUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(headers(tokenA)),
                        JobDescriptionResponse.class
                );

        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
        assertEquals(
                "Java Backend Developer",
                getResponse.getBody().getTitle()
        );

        // User A can list their job descriptions
        ResponseEntity<String> listResponse =
                restTemplate.exchange(
                        baseUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(headers(tokenA)),
                        String.class
                );

        assertEquals(HttpStatus.OK, listResponse.getStatusCode());
        assertTrue(listResponse.getBody().contains("Java Backend Developer"));

        // User A can update their job description
        JobDescriptionRequest updateRequest = createJobDescriptionRequest();
        updateRequest.setTitle("Junior Spring Boot Developer");

        ResponseEntity<JobDescriptionResponse> updateResponse =
                restTemplate.exchange(
                        resourceUrl,
                        HttpMethod.PUT,
                        new HttpEntity<>(updateRequest, headers(tokenA)),
                        JobDescriptionResponse.class
                );

        assertEquals(HttpStatus.OK, updateResponse.getStatusCode());
        assertEquals(
                "Junior Spring Boot Developer",
                updateResponse.getBody().getTitle()
        );

        // User B cannot retrieve User A's job description
        ResponseEntity<String> otherUserGetResponse =
                restTemplate.exchange(
                        resourceUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(headers(tokenB)),
                        String.class
                );

        assertEquals(HttpStatus.NOT_FOUND, otherUserGetResponse.getStatusCode());

        // User B cannot update User A's job description
        ResponseEntity<String> otherUserUpdateResponse =
                restTemplate.exchange(
                        resourceUrl,
                        HttpMethod.PUT,
                        new HttpEntity<>(
                                createJobDescriptionRequest(),
                                headers(tokenB)
                        ),
                        String.class
                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                otherUserUpdateResponse.getStatusCode()
        );

        // User B cannot delete User A's job description
        ResponseEntity<String> otherUserDeleteResponse =
                restTemplate.exchange(
                        resourceUrl,
                        HttpMethod.DELETE,
                        new HttpEntity<>(headers(tokenB)),
                        String.class
                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                otherUserDeleteResponse.getStatusCode()
        );

        // User A's job description must still exist
        ResponseEntity<JobDescriptionResponse> ownerFinalResponse =
                restTemplate.exchange(
                        resourceUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(headers(tokenA)),
                        JobDescriptionResponse.class
                );

        assertEquals(HttpStatus.OK, ownerFinalResponse.getStatusCode());
        assertEquals(
                "Junior Spring Boot Developer",
                ownerFinalResponse.getBody().getTitle()
        );

        // User A can delete their own job description
        ResponseEntity<Void> deleteResponse =
                restTemplate.exchange(
                        resourceUrl,
                        HttpMethod.DELETE,
                        new HttpEntity<>(headers(tokenA)),
                        Void.class
                );

        assertEquals(HttpStatus.NO_CONTENT, deleteResponse.getStatusCode());

        // Deleted job description is no longer accessible
        ResponseEntity<String> deletedGetResponse =
                restTemplate.exchange(
                        resourceUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(headers(tokenA)),
                        String.class
                );

        assertEquals(HttpStatus.NOT_FOUND, deletedGetResponse.getStatusCode());
    }

    @Test
    void shouldRejectUnauthenticatedAndInvalidJobDescriptionRequests() {

        String baseUrl = "http://localhost:" + port
                + "/api/job-descriptions";

        // Requests without JWT must be rejected
        ResponseEntity<String> unauthenticatedResponse =
                restTemplate.getForEntity(baseUrl, String.class);

        assertTrue(
                unauthenticatedResponse.getStatusCode() == HttpStatus.UNAUTHORIZED
                        || unauthenticatedResponse.getStatusCode() == HttpStatus.FORBIDDEN,
                "Unauthenticated requests must be rejected"
        );

        String token = registerAndLogin(
                "jdvalidation@example.com",
                "Job Description Validation User"
        );

        // A blank title must fail bean validation
        JobDescriptionRequest invalidRequest = createJobDescriptionRequest();
        invalidRequest.setTitle(" ");

        ResponseEntity<String> validationResponse =
                restTemplate.postForEntity(
                        baseUrl,
                        new HttpEntity<>(invalidRequest, headers(token)),
                        String.class
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                validationResponse.getStatusCode()
        );

        assertNotNull(validationResponse.getBody());
        assertTrue(validationResponse.getBody().contains("Validation failed"));
        assertTrue(validationResponse.getBody().contains("title"));
    }

    private JobDescriptionRequest createJobDescriptionRequest() {

        JobDescriptionRequest request = new JobDescriptionRequest();

        request.setTitle("Java Backend Developer");
        request.setCompany("Example Technologies");
        request.setDescription(
                "Looking for a Java developer with Spring Boot and MySQL experience."
        );
        request.setLocation("Hyderabad");

        return request;
    }
    private String registerAndLogin(String email, String name) {

        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setName(name);
        registerRequest.setEmail(email);
        registerRequest.setPassword("Password@123");

        ResponseEntity<String> registerResponse =
                restTemplate.postForEntity(
                        "http://localhost:" + port + "/auth/register",
                        registerRequest,
                        String.class
                );

        assertTrue(
                registerResponse.getStatusCode().is2xxSuccessful(),
                "Registration failed for " + email
        );

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail(email);
        loginRequest.setPassword("Password@123");

        ResponseEntity<AuthResponse> loginResponse =
                restTemplate.postForEntity(
                        "http://localhost:" + port + "/auth/login",
                        loginRequest,
                        AuthResponse.class
                );

        assertTrue(
                loginResponse.getStatusCode().is2xxSuccessful(),
                "Login failed for " + email
        );

        assertNotNull(loginResponse.getBody());

        return loginResponse.getBody().getToken();
    }

    private ResumeRequest createResumeRequest() {

        ResumeRequest request = new ResumeRequest();

        request.setName("Test Candidate");
        request.setEmail("candidate@example.com");
        request.setPhone("9876543210");
        request.setEducation("MCA");
        request.setSkills("Java, Spring Boot, MySQL");
        request.setExperience("Fresher");
        request.setProjects("CareerPilot AI");

        return request;
    }

    private HttpHeaders headers(String token) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        return headers;
    }

    @Test
    void shouldRejectUnauthenticatedAccessToProtectedEndpoint() {

        ResponseEntity<String> response =
                restTemplate.getForEntity(
                        "http://localhost:" + port + "/api/resumes",
                        String.class
                );

        assertTrue(
                response.getStatusCode() == HttpStatus.UNAUTHORIZED
                        || response.getStatusCode() == HttpStatus.FORBIDDEN,
                "Protected endpoint should reject unauthenticated requests"
        );
    }

    @Test
    void shouldAllowUnauthenticatedAccessToActuatorHealth() {

        ResponseEntity<String> response =
                restTemplate.getForEntity(
                        "http://localhost:" + port + "/actuator/health",
                        String.class
                );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("UP"));
    }

    @Test
    void shouldAllowCorsPreflightRequests() {

        HttpHeaders headers = new HttpHeaders();
        headers.setOrigin("http://localhost:3000");
        headers.set(
                "Access-Control-Request-Method",
                "GET"
        );

        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response =
                restTemplate.exchange(
                        "http://localhost:" + port + "/api/resumes",
                        HttpMethod.OPTIONS,
                        request,
                        String.class
                );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(
                "http://localhost:3000",
                response.getHeaders().getAccessControlAllowOrigin()
        );
     }
}