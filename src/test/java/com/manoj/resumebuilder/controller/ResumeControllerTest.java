//package com.manoj.resumebuilder.controller;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.manoj.resumebuilder.dto.request.ResumeRequest;
//import com.manoj.resumebuilder.dto.response.ResumeResponse;
//import com.manoj.resumebuilder.jwt.JwtUtil;
//import com.manoj.resumebuilder.service.ResumeService;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.http.MediaType;
//import org.springframework.security.test.context.support.WithMockUser;
//import org.springframework.test.context.bean.override.mockito.MockitoBean;
//import org.springframework.test.web.servlet.MockMvc;
//
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.when;
//import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
//
//@WebMvcTest(ResumeController.class)
//class ResumeControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
////
//    @MockitoBean
//    private ResumeService resumeService;
//
//    @MockitoBean
//    private JwtUtil jwtUtil;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    @Test
//    @WithMockUser(username = "manoj@example.com", roles = "USER")
//    void shouldCreateResume() throws Exception {
//
//        ResumeRequest request = new ResumeRequest();
//
//        request.setName("Manoj Panda");
//        request.setEmail("manoj@example.com");
//        request.setPhone("9876543210");
//        request.setEducation("B.Tech");
//        request.setSkills("Java, Spring Boot");
//        request.setExperience("4 Years");
//
//        ResumeResponse response = new ResumeResponse();
//
//        response.setId(1L);
//        response.setName("Manoj Panda");
//        response.setEmail("manoj@example.com");
//        response.setPhone("9876543210");
//        response.setEducation("B.Tech");
//        response.setSkills("Java, Spring Boot");
//        response.setExperience("4 Years");
//        response.setProjects("AI Resume Builder");
//        response.setGeneratedResume("Resume Generated Successfully");
//
//        when(resumeService.saveResume(any(ResumeRequest.class)))
//                .thenReturn(response);
//
//        mockMvc.perform(
//                        post("/api/resumes")
//                                .with(csrf())
//                                .contentType(MediaType.APPLICATION_JSON)
//                                .content(objectMapper.writeValueAsString(request))
//                )
//                .andExpect(status().isCreated())
//                .andExpect(jsonPath("$.name").value("Manoj Panda"))
//                .andExpect(jsonPath("$.email").value("manoj@example.com"));
//    }
//}