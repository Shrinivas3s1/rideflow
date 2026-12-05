package com.authservice.servieauth.service;

import com.authservice.servieauth.dto.LoginRequest;
import com.authservice.servieauth.dto.LoginResponse;
import com.authservice.servieauth.dto.MeResponse;
import com.authservice.servieauth.dto.RegisterRequest;
import com.authservice.servieauth.dto.RegisterResponse;

public interface AuthService {

    RegisterResponse register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
    MeResponse getCurrentUser(String email);
}
