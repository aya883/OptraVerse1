package tn.enicarthage.optraverse.authAndUser.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import tn.enicarthage.optraverse.authAndUser.entities.Role;
import tn.enicarthage.optraverse.authAndUser.entities.User;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    private static final String SECRET =
            "mySecretKeyForTestingPurposesOnlyMustBe256BitsLong!!";
    private static final long EXPIRATION = 86400000L; // 24 hours

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", SECRET);
        ReflectionTestUtils.setField(jwtUtil, "expiration", EXPIRATION);
    }

    private User createUser(String email, Role role) {
        User user = new User();
        user.setId(1L);
        user.setEmail(email);
        user.setPassword("encodedPassword");
        user.setRole(role);
        user.setEmailVerified(true);
        return user;
    }

    // ─── generateToken ───────────────────────────────────────────

    @Test
    void generateToken_shouldReturnNonNullToken() {
        User user = createUser("test@gmail.com", Role.JOB_SEEKER);
        String token = jwtUtil.generateToken(user);
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void generateToken_shouldContainThreeParts() {
        User user = createUser("test@gmail.com", Role.JOB_SEEKER);
        String token = jwtUtil.generateToken(user);
        // JWT format: header.payload.signature
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    void generateToken_shouldGenerateDifferentTokensForDifferentUsers() {
        User user1 = createUser("user1@gmail.com", Role.JOB_SEEKER);
        User user2 = createUser("user2@gmail.com", Role.RECRUITER);
        String token1 = jwtUtil.generateToken(user1);
        String token2 = jwtUtil.generateToken(user2);
        assertNotEquals(token1, token2);
    }

    // ─── extractEmail ─────────────────────────────────────────────

    @Test
    void extractEmail_shouldReturnCorrectEmail() {
        User user = createUser("test@gmail.com", Role.JOB_SEEKER);
        String token = jwtUtil.generateToken(user);
        String extractedEmail = jwtUtil.extractEmail(token);
        assertEquals("test@gmail.com", extractedEmail);
    }

    @Test
    void extractEmail_shouldWorkForRecruiterRole() {
        User user = createUser("recruiter@company.com", Role.RECRUITER);
        String token = jwtUtil.generateToken(user);
        assertEquals("recruiter@company.com", jwtUtil.extractEmail(token));
    }

    // ─── isTokenValid ─────────────────────────────────────────────

    @Test
    void isTokenValid_shouldReturnTrueForValidToken() {
        User user = createUser("test@gmail.com", Role.JOB_SEEKER);
        String token = jwtUtil.generateToken(user);
        assertTrue(jwtUtil.isTokenValid(token));
    }

    @Test
    void isTokenValid_shouldReturnFalseForTamperedToken() {
        User user = createUser("test@gmail.com", Role.JOB_SEEKER);
        String token = jwtUtil.generateToken(user);
        String tamperedToken = token + "tampered";
        assertFalse(jwtUtil.isTokenValid(tamperedToken));
    }

    @Test
    void isTokenValid_shouldReturnFalseForEmptyToken() {
        assertFalse(jwtUtil.isTokenValid(""));
    }

    @Test
    void isTokenValid_shouldReturnFalseForRandomString() {
        assertFalse(jwtUtil.isTokenValid("this.is.not.a.jwt"));
    }

    @Test
    void isTokenValid_shouldReturnFalseForExpiredToken() {
        // Set expiration to -1 (already expired)
        ReflectionTestUtils.setField(jwtUtil, "expiration", -1000L);
        User user = createUser("test@gmail.com", Role.JOB_SEEKER);
        String token = jwtUtil.generateToken(user);
        assertFalse(jwtUtil.isTokenValid(token));
    }

    // ─── Full flow ────────────────────────────────────────────────

    @Test
    void fullFlow_generateThenExtractThenValidate() {
        User user = createUser("fullflow@test.com", Role.JOB_SEEKER);
        String token = jwtUtil.generateToken(user);

        assertTrue(jwtUtil.isTokenValid(token));
        assertEquals("fullflow@test.com", jwtUtil.extractEmail(token));
    }

    @Test
    void fullFlow_recruiterTokenShouldBeValidAndExtractCorrectEmail() {
        User recruiter = createUser("recruiter@eni.tn", Role.RECRUITER);
        String token = jwtUtil.generateToken(recruiter);

        assertTrue(jwtUtil.isTokenValid(token));
        assertEquals("recruiter@eni.tn", jwtUtil.extractEmail(token));
    }
}