package com.antasena.auth.dto;

import com.antasena.auth.domain.UserRole;

public record AuthenticatedUser(String username, UserRole role) {
}
