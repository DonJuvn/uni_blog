package com.uniblog.auth;

import com.uniblog.auth.dto.LoginRequest;
import com.uniblog.auth.dto.LoginResponse;
import com.uniblog.auth.dto.RefreshRequest;
import com.uniblog.auth.dto.RegisterRequest;
import com.uniblog.security.JwtTokenProvider;
import com.uniblog.user.Role;
import com.uniblog.user.User;
import com.uniblog.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private RefreshToken testRefreshToken;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("test@example.com")
                .username("testuser")
                .passwordHash("encodedPassword")
                .role(Role.STUDENT)
                .isVerified(false)
                .isBanned(false)
                .build();

        testRefreshToken = RefreshToken.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .token("refresh-token-value")
                .expiresAt(LocalDateTime.now().plusDays(30))
                .build();
    }

    @Test
    void register_success() {
        RegisterRequest request = RegisterRequest.builder()
                .email("newuser@example.com")
                .username("newuser")
                .password("password123")
                .build();

        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        assertDoesNotThrow(() -> authService.register(request));

        verify(userRepository).existsByEmail("newuser@example.com");
        verify(userRepository).existsByUsername("newuser");
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_duplicateEmail_throwsException() {
        RegisterRequest request = RegisterRequest.builder()
                .email("test@example.com")
                .username("newuser")
                .password("password123")
                .build();

        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(request)
        );

        assertEquals("Email already registered: test@example.com", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_success() {
        LoginRequest request = LoginRequest.builder()
                .email("test@example.com")
                .password("password123")
                .build();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken("test@example.com", "password123"));
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(tokenProvider.generateAccessToken(anyString(), any(UUID), anyString()))
                .thenReturn("access-token");
        when(tokenProvider.generateRefreshToken(anyString(), any(UUID)))
                .thenReturn("refresh-token");

        LoginResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(900L, response.getExpiresIn());
        assertEquals("testuser", response.getUsername());
        assertEquals(Role.STUDENT, response.getRole());

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(refreshTokenRepository).deleteByUserId(testUser.getId());
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    void login_invalidCredentials() {
        LoginRequest request = LoginRequest.builder()
                .email("test@example.com")
                .password("wrongpassword")
                .build();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new RuntimeException("Authentication failed"));

        assertThrows(RuntimeException.class, () -> authService.login(request));

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(tokenProvider, never()).generateAccessToken(anyString(), any(UUID), anyString());
    }

    @Test
    void refresh_success() {
        RefreshRequest request = RefreshRequest.builder()
                .refreshToken("valid-refresh-token")
                .build();

        when(tokenProvider.validateToken("valid-refresh-token")).thenReturn(true);
        when(refreshTokenRepository.findByToken("valid-refresh-token"))
                .thenReturn(Optional.of(testRefreshToken));
        when(tokenProvider.generateAccessToken(anyString(), any(UUID), anyString()))
                .thenReturn("new-access-token");

        LoginResponse response = authService.refresh(request);

        assertNotNull(response);
        assertEquals("new-access-token", response.getAccessToken());
        assertEquals("valid-refresh-token", response.getRefreshToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(900L, response.getExpiresIn());
        assertEquals("testuser", response.getUsername());
        assertEquals(Role.STUDENT, response.getRole());
    }

    @Test
    void refresh_expiredToken() {
        RefreshRequest request = RefreshRequest.builder()
                .refreshToken("expired-token")
                .build();

        testRefreshToken.setExpiresAt(LocalDateTime.now().minusDays(1));

        when(tokenProvider.validateToken("expired-token")).thenReturn(true);
        when(refreshTokenRepository.findByToken("expired-token"))
                .thenReturn(Optional.of(testRefreshToken));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.refresh(request)
        );

        assertEquals("Refresh token expired", exception.getMessage());
        verify(refreshTokenRepository).delete(testRefreshToken);
    }

    @Test
    void logout_success() {
        RefreshRequest request = RefreshRequest.builder()
                .refreshToken("token-to-delete")
                .build();

        doNothing().when(refreshTokenRepository).deleteByToken("token-to-delete");

        assertDoesNotThrow(() -> authService.logout(request));

        verify(refreshTokenRepository).deleteByToken("token-to-delete");
    }
}
