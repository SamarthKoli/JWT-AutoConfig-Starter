package JwtAuthConfigure;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.jwt.autoconfig.starter.properties.JwtAuthProperties;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
@Deprecated(since = "1.0", forRemoval = true)
public class JwtTokenUtil {

    @Autowired
    private JwtAuthProperties jwtAuthProperties;

    /**
     * Generate JWT token from claims and subject
     * @param claims Map of claims to be included in token
     * @param subject Username or unique identifier
     * @return JWT token string
     */
    public String generateToken(Map<String, Object> claims, String subject) {
        return createToken(claims, subject, jwtAuthProperties.getExpiration());
    }

    /**
     * Generate JWT token with only subject (username)
     * @param subject Username or unique identifier
     * @return JWT token string
     */
    public String generateToken(String subject) {
        Map<String, Object> claims = new HashMap<>();
        return generateToken(claims, subject);
    }

    /**
     * Create JWT token with all parameters
     * @param claims Token claims
     * @param subject Token subject
     * @param expirationTime Token expiration time in milliseconds
     * @return JWT token
     */
    private String createToken(Map<String, Object> claims, String subject, long expirationTime) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationTime);

        return Jwts.builder()
                .addClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Get signing key from secret
     * @return Key object for signing
     */
    private Key getSigningKey() {
        byte[] keyBytes = jwtAuthProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Extract username from token
     * @param token JWT token
     * @return Username
     */
    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }

    /**
     * Extract expiration date from token
     * @param token JWT token
     * @return Expiration date
     */
    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }

    /**
     * Extract specific claim from token
     * @param token JWT token
     * @param claimsResolver Function to extract specific claim
     * @return Claim value
     */
    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Get all claims from token
     * @param token JWT token
     * @return Claims object
     */
    public Claims getAllClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Check if token is expired
     * @param token JWT token
     * @return True if expired, false otherwise
     */
    private Boolean isTokenExpired(String token) {
        try {
            final Date expiration = getExpirationDateFromToken(token);
            return expiration.before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        }
    }

    /**
     * Validate token for a specific user
     * @param token JWT token
     * @param subject Username to validate
     * @return True if token is valid for user, false otherwise
     */
    public Boolean validateToken(String token, String subject) {
        final String username = getUsernameFromToken(token);
        return (username.equals(subject) && !isTokenExpired(token));
    }

    /**
     * Validate token without subject verification
     * @param token JWT token
     * @return True if token structure is valid and not expired
     */
    public Boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
            return !isTokenExpired(token);
        } catch (SecurityException e) {
            handleJwtException("Invalid JWT signature: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            handleJwtException("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            handleJwtException("Expired JWT token: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            handleJwtException("Unsupported JWT token: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            handleJwtException("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }

    /**
     * Handle JWT exceptions
     * @param message Log message pattern
     * @param error Error message
     */
    private void handleJwtException(String message, String error) {
        System.err.println(message + error);
    }
}
