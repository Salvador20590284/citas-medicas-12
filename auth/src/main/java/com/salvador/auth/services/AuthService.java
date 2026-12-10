package com.salvador.auth.services;

import com.salvador.auth.dto.LoginRequest;
import com.salvador.auth.dto.TokenResponse;

public interface AuthService {
    TokenResponse autenticar(LoginRequest request) throws Exception;

}
