# JWT Auto-Configuration Spring Boot Starter

A production-ready Spring Boot starter for seamless JWT (JSON Web Token) authentication integration. This starter provides plug-and-play JWT token generation, validation, and request filtering with minimal configuration.

## 📋 Table of Contents

- [Features](#features)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Quick Start](#quick-start)
- [Configuration](#configuration)
- [Usage Guide](#usage-guide)
- [API Reference](#api-reference)
- [Example Use Case](#example-use-case)
- [Testing](#testing)
- [Architecture](#architecture)
- [Troubleshooting](#troubleshooting)

## ✨ Features

- **Zero Configuration Required** - Works out of the box with sensible defaults
- **Automatic Token Generation** - Generate JWT tokens with custom claims
- **Token Validation** - Validate tokens with or without username verification
- **Request Filtering** - Automatic JWT token extraction and validation from HTTP headers
- **Claims Extraction** - Easy extraction of username, expiration, and custom claims
- **Security Integrated** - Built on Spring Security for enterprise-grade protection
- **Exception Handling** - Comprehensive error handling for various JWT exceptions
- **Customizable** - Override default behavior with simple configuration properties

## 📦 Prerequisites

- **Java**: 21 or higher
- **Spring Boot**: 3.5.7 or higher
- **Maven**: 3.6.0 or higher
- **Spring Security**: Automatically included

## 🚀 Installation

### Step 1: Build and Install the Starter

```bash
# Clone or navigate to the JWT starter project
cd JwtAutoConfig

# Build and install to local Maven repository
mvn clean install
```

### Step 2: Add Dependency to Your Project

Add the following dependency to your Spring Boot project's `pom.xml`:

```xml
<dependency>
    <groupId>com.jwt.autoconfig.starter</groupId>
    <artifactId>JwtAutoConfig</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

## ⚡ Quick Start

### 1. Add Configuration to `application.properties`

```properties
# JWT Configuration
spring.application.name=MyAuthApp
jwt.auth.secret=your-super-secret-key-change-this-in-production
jwt.auth.expiration=86400000
jwt.auth.tokenPrefix=Bearer 
jwt.auth.headerString=Authorization
```

### 2. Inject JwtTokenUtil and Use It

```java
import com.jwt.autoconfig.starter.util.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @PostMapping("/login")
    public TokenResponse login(@RequestBody LoginRequest request) {
        // Validate credentials (implement your logic)
        String token = jwtTokenUtil.generateToken(request.getUsername());
        return new TokenResponse(token);
    }

    @PostMapping("/validate")
    public boolean validateToken(@RequestHeader("Authorization") String token) {
        String jwt = token.replace("Bearer ", "");
        return jwtTokenUtil.validateToken(jwt);
    }
}
```

## ⚙️ Configuration

### Complete Configuration Options

```properties
# JWT Secret Key (minimum 256 bits recommended for HS256)
jwt.auth.secret=your-super-secret-key-change-this-in-production

# Token expiration time in milliseconds (default: 86400000 = 24 hours)
jwt.auth.expiration=86400000

# Token prefix in Authorization header (default: "Bearer ")
jwt.auth.tokenPrefix=Bearer 

# HTTP header name for token (default: "Authorization")
jwt.auth.headerString=Authorization
```

### Security Best Practices

- **Change the default secret** in production to a strong, randomly generated key
- Use **environment variables** or **Spring Cloud Config** for secrets:

```properties
# Using environment variable
jwt.auth.secret=${JWT_SECRET_KEY}
jwt.auth.expiration=${JWT_EXPIRATION:86400000}
```

- Store secrets in **Spring Cloud Vault** or **AWS Secrets Manager** for production

## 📚 Usage Guide

### Generating Tokens

#### Basic Token Generation (Username Only)

```java
@Autowired
private JwtTokenUtil jwtTokenUtil;

// Generate token with just username
String token = jwtTokenUtil.generateToken("john.doe");
// Output: eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2huLmRvZSIsImlhdCI6MTcwMjEyMzQ1MCwiZXhwIjoxNzAyMjA5ODUwfQ...
```

#### Token Generation with Custom Claims

```java
import java.util.HashMap;
import java.util.Map;

Map<String, Object> claims = new HashMap<>();
claims.put("role", "ADMIN");
claims.put("email", "john.doe@example.com");
claims.put("department", "Engineering");

String token = jwtTokenUtil.generateToken(claims, "john.doe");
```

### Validating Tokens

#### Validate Token Structure (Signature & Expiration)

```java
String token = "eyJhbGciOiJIUzI1NiJ9...";

boolean isValid = jwtTokenUtil.validateToken(token);
// Returns true if token signature is valid and not expired, false otherwise
```

#### Validate Token for Specific User

```java
String token = "eyJhbGciOiJIUzI1NiJ9...";
String username = "john.doe";

boolean isValid = jwtTokenUtil.validateToken(token, username);
// Returns true only if token is valid AND belongs to john.doe
```

### Extracting Claims

#### Get Username from Token

```java
String token = "eyJhbGciOiJIUzI1NiJ9...";
String username = jwtTokenUtil.getUsernameFromToken(token);
// Output: "john.doe"
```

#### Get Token Expiration Date

```java
Date expirationDate = jwtTokenUtil.getExpirationDateFromToken(token);
// Check if token is about to expire
long timeToExpiry = expirationDate.getTime() - System.currentTimeMillis();
```

#### Get Specific Claims

```java
String role = jwtTokenUtil.getClaimFromToken(token, 
    claims -> (String) claims.get("role"));
// Output: "ADMIN"

// Or get all claims at once
io.jsonwebtoken.Claims allClaims = jwtTokenUtil.getAllClaimsFromToken(token);
String department = (String) allClaims.get("department");
```

### Using the Authentication Filter

The `JwtAuthenticationFilter` automatically extracts and validates tokens from HTTP requests:

```java
// Configuration class
import com.jwt.autoconfig.starter.filter.JwtAuthenticationFilter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
public class SecurityConfig {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private JwtAuthProperties jwtAuthProperties;

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(jwtTokenUtil, jwtAuthProperties);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .addFilterBefore(jwtAuthenticationFilter(), 
                org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class)
            .authorizeRequests()
            .requestMatchers("/auth/login").permitAll()
            .anyRequest().authenticated();
        
        return http.build();
    }
}
```

## 🔌 API Reference

### JwtTokenUtil

#### Methods

| Method | Signature | Description |
|--------|-----------|-------------|
| `generateToken` | `String generateToken(String subject)` | Generate token with subject only |
| `generateToken` | `String generateToken(Map<String, Object> claims, String subject)` | Generate token with claims |
| `validateToken` | `Boolean validateToken(String token)` | Validate token structure and expiration |
| `validateToken` | `Boolean validateToken(String token, String subject)` | Validate token for specific user |
| `getUsernameFromToken` | `String getUsernameFromToken(String token)` | Extract username from token |
| `getExpirationDateFromToken` | `Date getExpirationDateFromToken(String token)` | Extract expiration date |
| `getClaimFromToken` | `<T> T getClaimFromToken(String token, Function<Claims, T> resolver)` | Extract specific claim |
| `getAllClaimsFromToken` | `Claims getAllClaimsFromToken(String token)` | Get all claims from token |

### JwtAuthProperties

Configuration properties class with getters/setters for:

- `secret` - JWT signing secret
- `expiration` - Token expiration time (ms)
- `tokenPrefix` - Authorization header prefix
- `headerString` - Header name for token

### JwtAuthenticationFilter

Filters HTTP requests and:
- Extracts JWT token from Authorization header
- Validates token signature
- Sets authenticated user in SecurityContext
- Gracefully handles invalid tokens

## 💼 Example Use Case

### User Authentication & Authorization System

Here's a complete example implementing user login and protected endpoints:

#### 1. Controller Implementation

```java
import com.jwt.autoconfig.starter.util.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UserService userService; // Your user service

    // Login endpoint
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        // Validate credentials
        User user = userService.findByUsername(request.getUsername());
        
        if (user == null || !isPasswordValid(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(401).build();
        }

        // Create token with custom claims
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole());
        claims.put("userId", user.getId());
        claims.put("email", user.getEmail());

        String token = jwtTokenUtil.generateToken(claims, user.getUsername());

        return ResponseEntity.ok(new LoginResponse(token, user.getUsername()));
    }

    // Protected endpoint - Get current user profile
    @GetMapping("/profile")
    public ResponseEntity<UserProfile> getProfile() {
        String username = SecurityContextHolder.getContext()
            .getAuthentication().getName();
        
        User user = userService.findByUsername(username);
        return ResponseEntity.ok(new UserProfile(user));
    }

    // Validate token endpoint
    @PostMapping("/validate")
    public ResponseEntity<Boolean> validateToken(@RequestBody ValidateTokenRequest request) {
        boolean isValid = jwtTokenUtil.validateToken(request.getToken());
        return ResponseEntity.ok(isValid);
    }

    // Token refresh (if needed)
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refreshToken(
            @RequestHeader("Authorization") String authHeader) {
        
        String token = authHeader.replace("Bearer ", "");
        
        if (!jwtTokenUtil.validateToken(token)) {
            return ResponseEntity.status(401).build();
        }

        String username = jwtTokenUtil.getUsernameFromToken(token);
        String newToken = jwtTokenUtil.generateToken(username);
        
        return ResponseEntity.ok(new LoginResponse(newToken, username));
    }

    private boolean isPasswordValid(String raw, String encoded) {
        // Use Spring Security's PasswordEncoder in production
        return true; // Implement your password validation
    }
}
```

#### 2. Data Models

```java
@Data
@AllArgsConstructor
public class LoginRequest {
    private String username;
    private String password;
}

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String username;
    private String expiresIn = "24 hours";
}

@Data
@AllArgsConstructor
public class ValidateTokenRequest {
    private String token;
}

@Data
public class UserProfile {
    private String username;
    private String email;
    private String role;

    public UserProfile(User user) {
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.role = user.getRole();
    }
}
```

#### 3. Testing the API

```bash
# Login and get token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john.doe",
    "password": "password123"
  }'

# Response:
# {
#   "token": "eyJhbGciOiJIUzI1NiJ9...",
#   "username": "john.doe",
#   "expiresIn": "24 hours"
# }

# Use token to access protected endpoint
curl -X GET http://localhost:8080/api/auth/profile \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."

# Validate token
curl -X POST http://localhost:8080/api/auth/validate \
  -H "Content-Type: application/json" \
  -d '{
    "token": "eyJhbGciOiJIUzI1NiJ9..."
  }'
```

## 🧪 Testing

### Running Unit Tests

```bash
cd JwtAutoConfig
mvn test
```

### Test Coverage

The starter includes comprehensive tests for:

- Token generation with and without claims
- Username extraction from tokens
- Expiration date extraction
- Token validation (positive and negative cases)
- Invalid token rejection
- Claims extraction

### Test Examples

```java
@SpringBootTest
class JwtTokenUtilTest {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Test
    void testGenerateAndValidateToken() {
        String token = jwtTokenUtil.generateToken("testuser");
        assertTrue(jwtTokenUtil.validateToken(token, "testuser"));
    }

    @Test
    void testTokenWithCustomClaims() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", "ADMIN");
        
        String token = jwtTokenUtil.generateToken(claims, "admin");
        String username = jwtTokenUtil.getUsernameFromToken(token);
        
        assertEquals("admin", username);
    }
}
```

## 🏗️ Architecture

### Component Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                    HTTP Request                              │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
        ┌────────────────────────────────┐
        │  JwtAuthenticationFilter       │
        │  - Extracts token from header  │
        │  - Validates signature         │
        │  - Sets authentication         │
        └────────────┬───────────────────┘
                     │
                     ▼
    ┌──────────────────────────────────┐
    │    JwtTokenUtil                  │
    │  - generateToken()               │
    │  - validateToken()               │
    │  - extractClaims()               │
    └──────────────┬───────────────────┘
                   │
                   ▼
    ┌──────────────────────────────────┐
    │  JwtAuthProperties               │
    │  - secret                        │
    │  - expiration                    │
    │  - tokenPrefix                   │
    │  - headerString                  │
    └──────────────────────────────────┘
```

### Key Classes

- **JwtTokenUtil** - Core utility for token operations (JJWT wrapper)
- **JwtAuthProperties** - Externalized configuration (@ConfigurationProperties)
- **JwtAuthAutoConfiguration** - Spring Boot auto-configuration class
- **JwtAuthenticationFilter** - Custom filter for request processing
- **JJWT Library** - Underlying JWT implementation (v0.11.5)

## 🔒 Security Considerations

### Token Expiration

- Default expiration: 24 hours (86400000 ms)
- Configure based on security requirements
- Implement token refresh mechanism for longer sessions

### Secret Management

```properties
# Production - Use environment variables
jwt.auth.secret=${JWT_SECRET_KEY}

# Or Spring Cloud Config
# Or AWS Secrets Manager / HashiCorp Vault
```

### HTTPS Only

- Always transmit tokens over HTTPS in production
- Never expose tokens in URLs
- Use secure, HttpOnly cookies if possible

### CORS Configuration

```java
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOrigins("https://trusted-domain.com")
            .allowedMethods("GET", "POST", "PUT", "DELETE")
            .allowedHeaders("Authorization", "Content-Type")
            .allowCredentials(true);
    }
}
```

## 🐛 Troubleshooting

### Issue: "Cannot find symbol: class JwtTokenUtil"

**Solution**: Ensure the dependency is added to `pom.xml` and Maven is properly configured.

```bash
mvn clean install
mvn package
```

### Issue: Token always shows as invalid

**Solution**: Verify the secret key is consistent between token generation and validation:

```properties
# Ensure this is the SAME key used for generation
jwt.auth.secret=your-consistent-secret-key
```

### Issue: "Invalid JWT signature"

**Causes**:
- Secret key changed between token generation and validation
- Token was modified
- Token is from a different JWT service

### Issue: Tokens are not being extracted from requests

**Solution**: Verify the Authorization header format:

```
# Correct format
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...

# Wrong formats
Authorization: eyJhbGciOiJIUzI1NiJ9...  ❌ Missing "Bearer " prefix
Authorization: Basic eyJhbGciOiJIUzI1NiJ9... ❌ Wrong auth type
```

### Issue: "Unsupported JWT token" error

**Solution**: Ensure JJWT implementation JAR is in classpath (it should be included via Maven).

## 📝 Project Information

- **Version**: 0.0.1-SNAPSHOT
- **Java Compatibility**: 21+
- **Spring Boot Version**: 3.5.7+
- **License**: MIT (or your chosen license)
- **Author**: JWT Starter Team

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📞 Support

For issues, questions, or suggestions:

- Create an issue in the repository
- Check existing documentation
- Review unit tests for usage examples

## 📄 License

This project is open source and available under the MIT License.

---

**Made with ❤️ for the Spring Boot community**
