package com.resumebuilder.controller;

import com.resumebuilder.dto.request.LoginRequest;
import com.resumebuilder.dto.request.RegisterRequest;
import com.resumebuilder.dto.response.AuthResponse;
import com.resumebuilder.dto.response.MessageResponse;
import com.resumebuilder.service.UserService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public MessageResponse register(
            @Valid @RequestBody RegisterRequest request) {

        userService.register(request);

        return new MessageResponse(
                "User registered successfully"
        );
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request) {

        return new AuthResponse(
                userService.login(request)
        );
    }
}