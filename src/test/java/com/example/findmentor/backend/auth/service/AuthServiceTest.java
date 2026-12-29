
package com.example.findmentor.backend.auth.service;

import com.example.findmentor.backend.auth.dto.AuthResponse;
import com.example.findmentor.backend.auth.dto.LoginRequest;
import com.example.findmentor.backend.auth.dto.RegisterRequest;
import com.example.findmentor.backend.common.exception.EmailAlreadyExistsException;
import com.example.findmentor.backend.user.Role;
import com.example.findmentor.backend.user.User;
import com.example.findmentor.backend.user.repository.RoleRepository;
import com.example.findmentor.backend.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private Role userRole;

    private static final long EXPIRATION = 3600L;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                userRepository,
                roleRepository,
                passwordEncoder,
                authenticationManager,
                jwtService,
                EXPIRATION
        );

        registerRequest = new RegisterRequest();
        registerRequest.setFirstName("Test");
        registerRequest.setLastName("User");
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("password123");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("password123");

        userRole = new Role();
        userRole.setName("ROLE_USER");
    }

    @Test
    void registerShouldCreateUserAndReturnToken() {
        when(userRepository.existsByEmailIgnoreCase("test@example.com"))
                .thenReturn(false);
        when(roleRepository.findByName("ROLE_USER"))
                .thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");
        when(jwtService.generateToken(
                "test@example.com", List.of("ROLE_USER")))
                .thenReturn("jwt-token");

        AuthResponse result = authService.register(registerRequest);

        assertNotNull(result);
        assertEquals("Bearer", result.getTokenType());
        assertEquals(EXPIRATION, result.getExpiresIn());

        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("password123");
        verify(jwtService).generateToken(
                "test@example.com", List.of("ROLE_USER"));
    }

    @Test
    void registerShouldNormalizeEmail() {
        registerRequest.setEmail("  TEST@EXAMPLE.COM  ");

        when(userRepository.existsByEmailIgnoreCase("test@example.com"))
                .thenReturn(false);
        when(roleRepository.findByName("ROLE_USER"))
                .thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");
        when(jwtService.generateToken(
                "test@example.com", List.of("ROLE_USER")))
                .thenReturn("jwt-token");

        authService.register(registerRequest);

        verify(userRepository).existsByEmailIgnoreCase("test@example.com");
        verify(jwtService).generateToken(
                "test@example.com", List.of("ROLE_USER"));
    }

    @Test
    void registerShouldThrowWhenEmailAlreadyExists() {
        when(userRepository.existsByEmailIgnoreCase("test@example.com"))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> authService.register(registerRequest)
        );

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(roleRepository, passwordEncoder, jwtService);
    }

    @Test
    void registerShouldThrowWhenDefaultRoleDoesNotExist() {
        when(userRepository.existsByEmailIgnoreCase("test@example.com"))
                .thenReturn(false);
        when(roleRepository.findByName("ROLE_USER"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalStateException.class,
                () -> authService.register(registerRequest)
        );

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder, jwtService);
    }

    @Test
    void registerShouldEncodePassword() {
        when(userRepository.existsByEmailIgnoreCase("test@example.com"))
                .thenReturn(false);
        when(roleRepository.findByName("ROLE_USER"))
                .thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");
        when(jwtService.generateToken(
                "test@example.com", List.of("ROLE_USER")))
                .thenReturn("jwt-token");

        authService.register(registerRequest);

        verify(passwordEncoder).encode("password123");
    }

    @Test
    void loginShouldReturnTokenWhenCredentialsAreValid() {
        User user = new User();
        user.setRoles(Set.of(userRole));

        when(userRepository.findByEmailIgnoreCase("test@example.com"))
                .thenReturn(Optional.of(user));
        when(jwtService.generateToken(
                "test@example.com", List.of("ROLE_USER")))
                .thenReturn("jwt-token");

        AuthResponse result = authService.login(loginRequest);

        assertNotNull(result);
        assertEquals("Bearer", result.getTokenType());
        assertEquals(EXPIRATION, result.getExpiresIn());

        verify(authenticationManager).authenticate(any(
                UsernamePasswordAuthenticationToken.class));
        verify(jwtService).generateToken(
                "test@example.com", List.of("ROLE_USER"));
    }

    @Test
    void loginShouldNormalizeEmail() {
        loginRequest.setEmail("  TEST@EXAMPLE.COM  ");

        User user = new User();
        user.setRoles(Set.of(userRole));

        when(userRepository.findByEmailIgnoreCase("test@example.com"))
                .thenReturn(Optional.of(user));
        when(jwtService.generateToken(
                "test@example.com", List.of("ROLE_USER")))
                .thenReturn("jwt-token");

        authService.login(loginRequest);

        verify(authenticationManager).authenticate(
                new UsernamePasswordAuthenticationToken(
                        "test@example.com", "password123"));
        verify(userRepository).findByEmailIgnoreCase("test@example.com");
    }

    @Test
    void loginShouldNotGenerateTokenWhenAuthenticationFails() {
        doThrow(new RuntimeException("Bad credentials"))
                .when(authenticationManager)
                .authenticate(any(UsernamePasswordAuthenticationToken.class));

        assertThrows(
                RuntimeException.class,
                () -> authService.login(loginRequest)
        );

        verifyNoInteractions(jwtService);
        verify(userRepository, never()).findByEmailIgnoreCase(anyString());
    }

    @Test
    void loginShouldThrowWhenUserIsNotFoundAfterAuthentication() {
        when(userRepository.findByEmailIgnoreCase("test@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                java.util.NoSuchElementException.class,
                () -> authService.login(loginRequest)
        );

        verifyNoInteractions(jwtService);
    }

    @Test
    void loginShouldGenerateTokenWithUserRoles() {
        Role adminRole = new Role();
        adminRole.setName("ROLE_ADMIN");

        User user = new User();
        user.setRoles(Set.of(userRole, adminRole));

        when(userRepository.findByEmailIgnoreCase("test@example.com"))
                .thenReturn(Optional.of(user));
        when(jwtService.generateToken(
                eq("test@example.com"), anyList()))
                .thenReturn("jwt-token");

        AuthResponse result = authService.login(loginRequest);

        assertNotNull(result);

        verify(jwtService).generateToken(
                eq("test@example.com"),
                argThat(roles ->
                        roles.size() == 2
                                && roles.contains("ROLE_USER")
                                && roles.contains("ROLE_ADMIN")
                )
        );
    }
}
