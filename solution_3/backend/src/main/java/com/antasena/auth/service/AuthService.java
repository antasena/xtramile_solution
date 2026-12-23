package com.antasena.auth.service;

import com.antasena.auth.dto.AuthenticatedUser;
import com.antasena.auth.exception.InvalidCredentialsException;
import com.antasena.auth.repository.AppUserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    public AuthenticatedUser login(String username, String password) {
        return appUserRepository.findByUsername(username)
                .filter(user -> user.isEnabled())
                .filter(user -> passwordEncoder.matches(password, user.getPasswordHash()))
                .map(user -> new AuthenticatedUser(user.getUsername(), user.getRole()))
                .orElseThrow(InvalidCredentialsException::new);
    }
}
