package com.manoj.resumebuilder.integration;

import com.manoj.resumebuilder.ResumeBuilderApplication;
import com.manoj.resumebuilder.dto.request.ResumeRequest;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(
        classes = ResumeBuilderApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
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
    void shouldCreateResume() {

        ResumeRequest request = new ResumeRequest();

        request.setName("Manoj Panda");
        request.setEmail("manoj@example.com");
        request.setPhone("9876543210");
        request.setEducation("B.Tech");
        request.setSkills("Java, Spring Boot");
        request.setExperience("4 Years");
        request.setProjects("AI Resume Builder, E-commerce Application");



        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<ResumeRequest> entity =
                new HttpEntity<>(request, headers);

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        "http://localhost:" + port + "/api/resumes",
                        entity,
                        String.class
                );

        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
}