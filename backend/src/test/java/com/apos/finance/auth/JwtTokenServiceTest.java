package com.apos.finance.auth;

import com.apos.finance.auth.entity.User;
import com.apos.finance.auth.service.JwtTokenService;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class JwtTokenServiceTest {

    private static final String TEST_SECRET = "test-secret-must-be-at-least-32-chars-long";

    private JwtTokenService jwtTokenService;
    private User testUser;

    @BeforeEach
    void setUp() {
        jwtTokenService = new JwtTokenService(TEST_SECRET);
        ReflectionTestUtils.setField(jwtTokenService, "accessTokenExpiryMinutes", 15L);
        ReflectionTestUtils.setField(jwtTokenService, "refreshTokenExpiryDays", 7L);
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("user@example.com")
                .provider("GOOGLE")
                .workspaceId(UUID.randomUUID())
                .displayName("Test User")
                .build();
    }

    @Test
    void issueAccessToken_containsRequiredClaims() throws Exception {
        String token = jwtTokenService.issueAccessToken(testUser);

        SignedJWT jwt = SignedJWT.parse(token);
        JWSVerifier verifier = new MACVerifier(TEST_SECRET.getBytes());
        assertThat(jwt.verify(verifier)).isTrue();
        assertThat(jwt.getHeader().getAlgorithm()).isEqualTo(JWSAlgorithm.HS256);

        var claims = jwt.getJWTClaimsSet();
        assertThat(claims.getSubject()).isEqualTo(testUser.getId().toString());
        assertThat(claims.getStringClaim("workspace_id")).isEqualTo(testUser.getWorkspaceId().toString());
        assertThat(claims.getStringClaim("email")).isEqualTo(testUser.getEmail());
        assertThat(claims.getStringClaim("provider")).isEqualTo(testUser.getProvider());
        assertThat(claims.getStringClaim("type")).isEqualTo("access");
    }

    @Test
    void accessToken_expiresAfter15Minutes() throws Exception {
        String token = jwtTokenService.issueAccessToken(testUser);

        SignedJWT jwt = SignedJWT.parse(token);
        Date expiry = jwt.getJWTClaimsSet().getExpirationTime();

        Instant expectedExpiry = Instant.now().plus(15, ChronoUnit.MINUTES);
        assertThat(expiry.toInstant()).isCloseTo(expectedExpiry, within(5, ChronoUnit.SECONDS));
    }

    @Test
    void refreshToken_expiresAfter7Days() throws Exception {
        String token = jwtTokenService.issueRefreshToken(testUser);

        SignedJWT jwt = SignedJWT.parse(token);
        Date expiry = jwt.getJWTClaimsSet().getExpirationTime();

        Instant expectedExpiry = Instant.now().plus(7, ChronoUnit.DAYS);
        assertThat(expiry.toInstant()).isCloseTo(expectedExpiry, within(5, ChronoUnit.SECONDS));
    }

    @Test
    void refreshToken_doesNotContainSensitiveClaims() throws Exception {
        String token = jwtTokenService.issueRefreshToken(testUser);

        SignedJWT jwt = SignedJWT.parse(token);
        var claims = jwt.getJWTClaimsSet();

        assertThat(claims.getStringClaim("email")).isNull();
        assertThat(claims.getStringClaim("workspace_id")).isNull();
        assertThat(claims.getStringClaim("provider")).isNull();
        assertThat(claims.getStringClaim("type")).isEqualTo("refresh");
    }
}
