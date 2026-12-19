package com.resumebuilder.jwt;

import jakarta.servlet.FilterChain;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import com.resumebuilder.jwt.JwtFilter;
import com.resumebuilder.jwt.JwtUtil;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtFilterTest {

    private static final String TEST_SECRET =
            "CareerPilotTestSecretKey12345678901234567890";

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldAuthenticateRequestWithValidToken() throws Exception {

        JwtUtil jwtUtil = new JwtUtil(TEST_SECRET, 60000);
        JwtFilter jwtFilter = new JwtFilter(jwtUtil);

        String token = jwtUtil.generateToken("test@example.com");

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/resumes");
        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        jwtFilter.doFilter(request, response, filterChain);

        assertNotNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        assertEquals(
                "test@example.com",
                SecurityContextHolder.getContext()
                        .getAuthentication().getPrincipal()
        );

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldNotAuthenticateRequestWithInvalidToken() throws Exception {

        JwtUtil jwtUtil = new JwtUtil(TEST_SECRET, 60000);
        JwtFilter jwtFilter = new JwtFilter(jwtUtil);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/resumes");
        request.addHeader("Authorization", "Bearer invalid.test.token");

        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        jwtFilter.doFilter(request, response, filterChain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldContinueWithoutAuthenticationWhenTokenIsMissing() throws Exception {

        JwtUtil jwtUtil = new JwtUtil(TEST_SECRET, 60000);
        JwtFilter jwtFilter = new JwtFilter(jwtUtil);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/resumes");

        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        jwtFilter.doFilter(request, response, filterChain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(filterChain).doFilter(request, response);
    }
}
