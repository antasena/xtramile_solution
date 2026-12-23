package com.antasena.auth.controller;

import com.antasena.auth.dto.AuthenticatedUser;
import com.antasena.auth.dto.LoginRequest;
import com.antasena.auth.dto.LoginResponse;
import com.antasena.auth.service.AuthService;
import com.antasena.auth.service.JwtTokenService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtTokenService tokenService;

    public AuthController(AuthService authService, JwtTokenService tokenService) {
        this.authService = authService;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        AuthenticatedUser user = authService.login(request.username(), request.password());
        String token = tokenService.createToken(user.username(), user.role());
        return new LoginResponse(token, "Bearer", JwtTokenService.EXPIRES_IN_SECONDS, user.username());
    }
}
