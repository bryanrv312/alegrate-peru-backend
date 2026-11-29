package com.alegrateperu.backend.service;

import com.alegrateperu.backend.dto.AuthResponse;
import com.alegrateperu.backend.dto.LoginRequest;
import com.alegrateperu.backend.dto.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
