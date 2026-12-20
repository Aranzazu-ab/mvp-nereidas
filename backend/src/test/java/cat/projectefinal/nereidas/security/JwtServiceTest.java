package cat.projectefinal.nereidas.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import io.jsonwebtoken.security.WeakKeyException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.Date;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String TEST_SECRET = "dGhpc2lzYXZlcnlzZWN1cmVzZWNyZXRrZXlmb3Jqd3R0ZXN0aW5nMTIz";
    private static final String OTHER_SECRET = "YW5vdGhlcnZlcnlzZWN1cmVzZWNyZXRrZXlmb3Jqd3R0ZXN0aW5nNDU2";
    private static final long EXPIRATION_MS = 3_600_000L;

    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", TEST_SECRET);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", EXPIRATION_MS);

        userDetails = new User(
                "diver01",
                "encodedPassword",
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_DIVER"))
        );
    }

    @Test
    void generateToken_shouldCreateValidTokenWithUsernameAndExpiration() {
        long beforeGeneration = System.currentTimeMillis();

        String token = jwtService.generateToken(userDetails);

        assertNotNull(token);
        assertEquals(3, token.split("\\.").length);
        assertEquals("diver01", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, userDetails));

        Date expiration = jwtService.extractExpiration(token);
        assertNotNull(expiration);
        assertTrue(expiration.getTime() >= beforeGeneration + EXPIRATION_MS - 2000);
    }

    @Test
    void generateTokenWithExtraClaims_shouldIncludeCustomClaims() {
        Map<String, Object> extraClaims = Map.of("role", "ROLE_DIVER");

        String token = jwtService.generateToken(extraClaims, userDetails);

        String roleClaim = jwtService.extractClaim(token, claims -> claims.get("role", String.class));
        assertEquals("ROLE_DIVER", roleClaim);
        assertEquals("diver01", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    void extractClaim_shouldReturnStandardClaims() {
        String token = jwtService.generateToken(userDetails);

        String subject = jwtService.extractClaim(token, Claims::getSubject);
        Date issuedAt = jwtService.extractClaim(token, Claims::getIssuedAt);

        assertEquals("diver01", subject);
        assertNotNull(issuedAt);
        assertFalse(issuedAt.after(new Date()));
    }

    @Test
    void isTokenValid_shouldReturnFalse_whenUsernameDoesNotMatch() {
        String token = jwtService.generateToken(userDetails);
        UserDetails otherUser = new User(
                "otherDiver",
                "encodedPassword",
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_DIVER"))
        );

        assertFalse(jwtService.isTokenValid(token, otherUser));
    }

    @Test
    void isTokenValid_shouldThrowExpiredJwtException_whenTokenIsExpired() {
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", -1_000L);
        String expiredToken = jwtService.generateToken(userDetails);

        assertThrows(ExpiredJwtException.class, () -> jwtService.extractUsername(expiredToken));
        assertThrows(ExpiredJwtException.class, () -> jwtService.isTokenValid(expiredToken, userDetails));
    }

    @Test
    void extractUsername_shouldThrowSignatureException_whenSignedWithDifferentSecret() {
        JwtService otherJwtService = new JwtService();
        ReflectionTestUtils.setField(otherJwtService, "secretKey", OTHER_SECRET);
        ReflectionTestUtils.setField(otherJwtService, "jwtExpiration", EXPIRATION_MS);

        String tokenFromOtherKey = otherJwtService.generateToken(userDetails);

        assertThrows(SignatureException.class, () -> jwtService.extractUsername(tokenFromOtherKey));
        assertThrows(SignatureException.class, () -> jwtService.isTokenValid(tokenFromOtherKey, userDetails));
    }

    @Test
    void extractUsername_shouldThrowSignatureException_whenTokenIsTampered() {
        String validToken = jwtService.generateToken(userDetails);
        String[] parts = validToken.split("\\.");
        char lastChar = parts[2].charAt(parts[2].length() - 1);
        char alteredChar = (lastChar == 'A') ? 'B' : 'A';
        String tamperedToken = parts[0] + "." + parts[1] + "."
                + parts[2].substring(0, parts[2].length() - 1) + alteredChar;

        assertThrows(SignatureException.class, () -> jwtService.extractUsername(tamperedToken));
    }

    @Test
    void extractUsername_shouldThrowMalformedJwtException_whenTokenIsMalformed() {
        assertThrows(MalformedJwtException.class, () -> jwtService.extractUsername("esto.no.es.un.jwt"));
        assertThrows(MalformedJwtException.class, () -> jwtService.extractUsername("token_sin_puntos"));
    }

    @Test
    void extractUsername_shouldThrowIllegalArgumentException_whenTokenIsNullOrBlank() {
        assertThrows(IllegalArgumentException.class, () -> jwtService.extractUsername(null));
        assertThrows(IllegalArgumentException.class, () -> jwtService.extractUsername(""));
        assertThrows(IllegalArgumentException.class, () -> jwtService.extractUsername("   "));
    }

    @Test
    void generateToken_shouldThrowWeakKeyException_whenSecretKeyIsTooShort() {
        ReflectionTestUtils.setField(jwtService, "secretKey", "c2hvcnQ=");

        assertThrows(WeakKeyException.class, () -> jwtService.generateToken(userDetails));
    }
}
