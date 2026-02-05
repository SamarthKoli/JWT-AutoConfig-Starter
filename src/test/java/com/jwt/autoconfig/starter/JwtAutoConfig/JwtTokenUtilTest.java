package com.jwt.autoconfig.starter.JwtAutoConfig;

import com.jwt.autoconfig.starter.properties.JwtAuthProperties;
import com.jwt.autoconfig.starter.util.JwtTokenUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DisplayName("JWT Token Utility Tests")
class JwtTokenUtilTest {

    private JwtTokenUtil jwtTokenUtil;
    private JwtAuthProperties jwtAuthProperties;

    @BeforeEach
    void setUp() {
        // Initialize properties
        jwtAuthProperties = new JwtAuthProperties();
        jwtAuthProperties.setSecret("defaultSecretKeyForJWTTokenGenerationPleaseChangeThis");
        jwtAuthProperties.setExpiration(86400000); // 24 hours

        // Initialize token util
        jwtTokenUtil = new JwtTokenUtil();
        
        // Manually set the properties since we're not using Autowired in test
        try {
            java.lang.reflect.Field field = JwtTokenUtil.class.getDeclaredField("jwtAuthProperties");
            field.setAccessible(true);
            field.set(jwtTokenUtil, jwtAuthProperties);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to set jwtAuthProperties: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Should generate token with username only")
    void testGenerateTokenWithUsername() {
        String token = jwtTokenUtil.generateToken("testuser");
        assertNotNull(token, "Token should not be null");
        assertFalse(token.isEmpty(), "Token should not be empty");
    }

    @Test
    @DisplayName("Should generate token with claims and username")
    void testGenerateTokenWithClaims() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", "ADMIN");
        claims.put("email", "test@example.com");

        String token = jwtTokenUtil.generateToken(claims, "testuser");
        assertNotNull(token, "Token should not be null");
        assertFalse(token.isEmpty(), "Token should not be empty");
    }

    @Test
    @DisplayName("Should extract username from token")
    void testGetUsernameFromToken() {
        String username = "testuser";
        String token = jwtTokenUtil.generateToken(username);

        String extractedUsername = jwtTokenUtil.getUsernameFromToken(token);
        assertEquals(username, extractedUsername, "Extracted username should match original");
    }

    @Test
    @DisplayName("Should extract expiration date from token")
    void testGetExpirationDateFromToken() {
        String token = jwtTokenUtil.generateToken("testuser");
        java.util.Date expirationDate = jwtTokenUtil.getExpirationDateFromToken(token);

        assertNotNull(expirationDate, "Expiration date should not be null");
        assertTrue(expirationDate.getTime() > System.currentTimeMillis(), 
                  "Expiration date should be in the future");
    }

    @Test
    @DisplayName("Should validate token successfully")
    void testValidateToken() {
        String token = jwtTokenUtil.generateToken("testuser");
        assertTrue(jwtTokenUtil.validateToken(token, "testuser"), 
                  "Token should be valid for the same user");
    }

    @Test
    @DisplayName("Should reject token with different username")
    void testValidateTokenWithDifferentUsername() {
        String token = jwtTokenUtil.generateToken("user1");
        assertFalse(jwtTokenUtil.validateToken(token, "user2"), 
                   "Token should not be valid for different user");
    }

    @Test
    @DisplayName("Should validate token without username verification")
    void testValidateTokenStructure() {
        String token = jwtTokenUtil.generateToken("testuser");
        assertTrue(jwtTokenUtil.validateToken(token), 
                  "Valid token should pass structure validation");
    }

    @Test
    @DisplayName("Should reject invalid token")
    void testValidateInvalidToken() {
        String invalidToken = "invalid.token.here";
        assertFalse(jwtTokenUtil.validateToken(invalidToken), 
                   "Invalid token should fail validation");
    }

    @Test
    @DisplayName("Should extract claims from token")
    void testGetAllClaimsFromToken() {
        String username = "testuser";
        String token = jwtTokenUtil.generateToken(username);

        io.jsonwebtoken.Claims claims = jwtTokenUtil.getAllClaimsFromToken(token);
        assertNotNull(claims, "Claims should not be null");
        assertEquals(username, claims.getSubject(), "Subject should match username");
    }
}
