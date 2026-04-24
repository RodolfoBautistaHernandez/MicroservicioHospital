package com.rodolfo.auth.services;

import com.rodolfo.auth.dto.LoginRequest;
import com.rodolfo.auth.dto.TokenResponse;

public interface AuthService {

    TokenResponse autenticar(LoginRequest request) throws Exception;
}
