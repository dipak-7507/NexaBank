package com.nexbank.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.nexbank.auth.config.JwtProperties;
import com.nexbank.auth.dto.LoginRequest;
import com.nexbank.auth.dto.RegisterRequest;
import com.nexbank.auth.dto.TokenResponse;
import com.nexbank.auth.dto.UserResponse;
import com.nexbank.auth.entity.Role;
import com.nexbank.auth.entity.User;
import com.nexbank.auth.exception.ApiException;
import com.nexbank.auth.repository.RefreshTokenRepository;
import com.nexbank.auth.repository.UserRepository;
import com.nexbank.auth.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private AuthService authService;

    @BeforeEach
    void setUp() {
        JwtProperties props = new JwtProperties();
        props.setSecret("TestSecretKeyThatIsAtLeast32CharsLong123");
        JwtService jwtService = new JwtService(props);
        authService = new AuthService(userRepository, refreshTokenRepository,
                passwordEncoder, jwtService, props);
    }

    @Test
    void register_createsCustomerAndHashesPassword() {
        when(userRepository.existsByEmail("a@test.com")).thenReturn(false);

        UserResponse response = authService.register(
                new RegisterRequest("A@Test.com", "Password123", "Alice"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertThat(response.role()).isEqualTo("CUSTOMER");
        assertThat(saved.getEmail()).isEqualTo("a@test.com");
        assertThat(saved.getPasswordHash()).isNotEqualTo("Password123");
        assertThat(passwordEncoder.matches("Password123", saved.getPasswordHash())).isTrue();
    }

    @Test
    void register_duplicateEmail_throwsConflict() {
        when(userRepository.existsByEmail("a@test.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(
                new RegisterRequest("a@test.com", "Password123", "Alice")))
                .isInstanceOf(ApiException.class)
                .extracting(e -> ((ApiException) e).getStatus())
                .isEqualTo(HttpStatus.CONFLICT);

        verify(userRepository, never()).save(any());
    }

    @Test
    void login_wrongPassword_throwsUnauthorized() {
        User user = new User("a@test.com", passwordEncoder.encode("Password123"), "Alice", Role.CUSTOMER);
        when(userRepository.findByEmail("a@test.com")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.login(new LoginRequest("a@test.com", "wrong")))
                .isInstanceOf(ApiException.class)
                .extracting(e -> ((ApiException) e).getStatus())
                .isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void login_unknownEmail_throwsSameUnauthorized() {
        when(userRepository.findByEmail("x@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("x@test.com", "whatever")))
                .isInstanceOf(ApiException.class)
                .hasMessage("Invalid email or password");
    }
}