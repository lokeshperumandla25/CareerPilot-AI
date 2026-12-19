package com.resumebuilder.service;

import com.resumebuilder.dto.request.LoginRequest;
import com.resumebuilder.dto.request.RegisterRequest;
import com.resumebuilder.dto.response.UserResponse;

public interface UserService {

    UserResponse register(RegisterRequest request);

    String login(LoginRequest request);
}