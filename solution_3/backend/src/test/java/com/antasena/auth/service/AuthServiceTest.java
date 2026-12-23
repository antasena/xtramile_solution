package com.antasena.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.antasena.auth.domain.AppUser;
import com.antasena.auth.domain.UserRole;
import com.antasena.auth.dto.AuthenticatedUser;
import com.antasena.auth.exception.InvalidCredentialsException;
import com.antasena.auth.repository.AppUserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Test
    void authenticatesEnabledUserWithMatchingPassword() {
        String hash = new BCryptPasswordEncoder().encode("Demo123!");
        when(appUserRepository.findByUsername("demo"))
                .thenReturn(Optional.of(new AppUser("demo", hash)));

        AuthenticatedUser user = new AuthService(appUserRepository).login("demo", "Demo123!");

        assertThat(user.username()).isEqualTo("demo");
        assertThat(user.role()).isEqualTo(UserRole.USER);
    }

    @Test
    void rejectsWrongPassword() {
        String hash = new BCryptPasswordEncoder().encode("Demo123!");
        when(appUserRepository.findByUsername("demo"))
                .thenReturn(Optional.of(new AppUser("demo", hash)));

        assertThatThrownBy(() -> new AuthService(appUserRepository).login("demo", "wrong"))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void rejectsDisabledUser() {
        String hash = new BCryptPasswordEncoder().encode("Demo123!");
        AppUser user = new AppUser("demo", hash);
        user.setEnabled(false);
        when(appUserRepository.findByUsername("demo")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> new AuthService(appUserRepository).login("demo", "Demo123!"))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void rejectsUnknownUser() {
        when(appUserRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> new AuthService(appUserRepository).login("missing", "Demo123!"))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
