package com.alegrateperu.backend.service;

import com.alegrateperu.backend.dto.AuthResponse;
import com.alegrateperu.backend.dto.GoogleAuthRequest;
import com.alegrateperu.backend.dto.LoginRequest;
import com.alegrateperu.backend.dto.RegisterRequest;
import com.alegrateperu.backend.dto.SupabaseAuthRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse loginWithGoogle(GoogleAuthRequest request);

    AuthResponse loginWithSupabase(SupabaseAuthRequest request);

    boolean emailExists(String email);
}
