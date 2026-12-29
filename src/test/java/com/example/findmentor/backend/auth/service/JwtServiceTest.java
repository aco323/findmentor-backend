
package com.example.findmentor.backend.auth.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @Mock
    private JwtEncoder jwtEncoder;

    private JwtService jwtService;

    private final String issuer = "findmentor";
    private final long expiration = 3600;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(jwtEncoder, issuer, expiration);
    }

    @Test
    void shouldGenerateTokenSuccessfully() {
        Jwt jwt = mock(Jwt.class);

        when(jwt.getTokenValue()).thenReturn("test-jwt-token");
        when(jwtEncoder.encode(any(JwtEncoderParameters.class)))
                .thenReturn(jwt);

        String token = jwtService.generateToken(
                "user@example.com",
                List.of("ROLE_USER")
        );

        assertThat(token).isEqualTo("test-jwt-token");

        verify(jwtEncoder).encode(any(JwtEncoderParameters.class));
    }

    @Test
    void shouldSetCorrectSubject() {
        ArgumentCaptor<JwtEncoderParameters> captor =
                ArgumentCaptor.forClass(JwtEncoderParameters.class);

        Jwt jwt = mock(Jwt.class);
        when(jwt.getTokenValue()).thenReturn("test-token");
        when(jwtEncoder.encode(captor.capture())).thenReturn(jwt);

        jwtService.generateToken(
                "user@example.com",
                List.of("ROLE_USER")
        );

        JwtEncoderParameters parameters = captor.getValue();

        assertThat(parameters.getClaims().getSubject())
                .isEqualTo("user@example.com");
    }

    @Test
    void shouldSetCorrectRoles() {
        ArgumentCaptor<JwtEncoderParameters> captor =
                ArgumentCaptor.forClass(JwtEncoderParameters.class);

        Jwt jwt = mock(Jwt.class);
        when(jwt.getTokenValue()).thenReturn("test-token");
        when(jwtEncoder.encode(captor.capture())).thenReturn(jwt);

        List<String> roles = List.of("ROLE_USER", "ROLE_ADMIN");

        jwtService.generateToken("user@example.com", roles);

        assertThat(parametersClaims(captor).getClaimAsStringList("roles"))
                .containsExactly("ROLE_USER", "ROLE_ADMIN");
    }

    @Test
    void shouldSetCorrectIssuer() {
        ArgumentCaptor<JwtEncoderParameters> captor =
                ArgumentCaptor.forClass(JwtEncoderParameters.class);

        Jwt jwt = mock(Jwt.class);
        when(jwt.getTokenValue()).thenReturn("test-token");
        when(jwtEncoder.encode(captor.capture())).thenReturn(jwt);

        jwtService.generateToken(
                "user@example.com",
                List.of("ROLE_USER")
        );

        Object actualIssuer = parametersClaims(captor).getClaim("iss");

        assertThat(actualIssuer.toString()).isEqualTo(issuer);
    }

    @Test
    void shouldSetIssuedAtTimestamp() {
        ArgumentCaptor<JwtEncoderParameters> captor =
                ArgumentCaptor.forClass(JwtEncoderParameters.class);

        Jwt jwt = mock(Jwt.class);
        when(jwt.getTokenValue()).thenReturn("test-token");
        when(jwtEncoder.encode(captor.capture())).thenReturn(jwt);

        Instant before = Instant.now();

        jwtService.generateToken(
                "user@example.com",
                List.of("ROLE_USER")
        );

        Instant after = Instant.now();

        Instant issuedAt = parametersClaims(captor).getIssuedAt();

        assertThat(issuedAt).isNotNull();
        assertThat(issuedAt).isBetween(before, after);
    }

    @Test
    void shouldSetCorrectExpirationTimestamp() {
        ArgumentCaptor<JwtEncoderParameters> captor =
                ArgumentCaptor.forClass(JwtEncoderParameters.class);

        Jwt jwt = mock(Jwt.class);
        when(jwt.getTokenValue()).thenReturn("test-token");
        when(jwtEncoder.encode(captor.capture())).thenReturn(jwt);

        jwtService.generateToken(
                "user@example.com",
                List.of("ROLE_USER")
        );

        Instant issuedAt = parametersClaims(captor).getIssuedAt();
        Instant expiresAt = parametersClaims(captor).getExpiresAt();

        assertThat(expiresAt)
                .isEqualTo(issuedAt.plusSeconds(expiration));
    }

    @Test
    void shouldUseRS256SignatureAlgorithm() {
        ArgumentCaptor<JwtEncoderParameters> captor =
                ArgumentCaptor.forClass(JwtEncoderParameters.class);

        Jwt jwt = mock(Jwt.class);
        when(jwt.getTokenValue()).thenReturn("test-token");
        when(jwtEncoder.encode(captor.capture())).thenReturn(jwt);

        jwtService.generateToken(
                "user@example.com",
                List.of("ROLE_USER")
        );

        assertThat(captor.getValue().getJwsHeader().getAlgorithm().getName())
                .isEqualTo("RS256");
    }

    private org.springframework.security.oauth2.jwt.JwtClaimsSet
    parametersClaims(ArgumentCaptor<JwtEncoderParameters> captor) {
        return captor.getValue().getClaims();
    }
}
