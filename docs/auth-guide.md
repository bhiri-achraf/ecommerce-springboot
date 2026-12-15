# Auth guide: email + password

This guide adds login to the shop. Do the steps **in order**. After each step the app starts, so test it and commit before the next one.

| Step | What you build | Done |
|---|---|---|
| 1 | Add Spring Security and the secret key | ☐ |
| 2 | Register | ☐ |
| 3 | Create the access token (JWT) | ☐ |
| 4 | Login, refresh, logout | ☐ |
| 5 | Close the doors (`/api/admin/**`) | ☐ |
| 6 | Replace `/users/{userId}` with `/me` | ☐ |

Every step has the same parts: **Why**, **Add**, **Check**.
File names are written from `src/main/java/com/shop/ecommerce/`, except when they start with `src/`, or for `pom.xml`, `.env` and `.gitignore`.

---

## The idea first

1. The user sends their **email and password** once.
2. We compare the password with the **hash** in the database.
3. If it's correct, we give back **two tokens**.
4. For every next request, the user sends the access token, not the password.

| | Access token | Refresh token |
|---|---|---|
| What is it? | a JWT: user id + role + expiry date, signed | a long random text |
| Lives | 15 minutes | 30 days |
| Saved in the database? | no | yes, only its hash (table `session`) |
| Sent | with every request | only to `/api/auth/refresh` and `/api/auth/logout` |
| Can we cancel it? | no, it ends alone | yes |

**Why two?** The access token can't be cancelled, so it must be short. But nobody wants to type a password every 15 minutes, so the refresh token gets a new one.

Words to know:

| Word | Meaning |
|---|---|
| Authentication | who are you? If we don't know → **401** |
| Authorization | are you allowed? If not → **403** |
| Hash | one direction only: password → hash. You can't go back |
| `SecurityFilterChain` | the checks that every request passes **before** your controllers |
| Signed | people can **read** a JWT, but can't **change** it. So never put a secret in it |

---

## Step 1: Add Spring Security

### Why

- When you add Spring Security, it closes **every** URL. So we add a config that leaves them open for now, and close them in step 5.
- The **secret key** signs the tokens. Anyone who has it can create a token that says "I'm an admin". So it lives in `.env`, a file that never goes to GitHub.
- The dependency has "oauth2" in its name. We only use its JWT part.

### Add

**`pom.xml`**, inside `<dependencies>`, then reload Maven:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security-oauth2-resource-server</artifactId>
</dependency>
```

**`.gitignore`**, at the end. Do this **before** you create the file:

```
.env
```

**`.env`**: run this one time in PowerShell, in the project folder (where `pom.xml` is). It creates the file with a random key:

```powershell
$b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); "JWT_SECRET=" + [Convert]::ToBase64String($b) | Out-File .env -Encoding ascii
```

**`src/main/resources/application.properties`**, at the end:

```properties
spring.config.import=optional:file:.env[.properties]
app.jwt.secret=${JWT_SECRET}
app.jwt.access-token-minutes=15
app.refresh-token-days=30
```

**`auth/SecurityConfig.java`**

```java
package com.shop.ecommerce.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()); // for now! step 5 closes the doors
        return http.build();
    }
}
```

- `csrf` disabled: CSRF attacks use cookies that the browser sends alone. We send the token ourselves in a header, so we don't need this protection.
- `STATELESS`: Spring keeps nothing in memory. Each request brings its own token.

### Check

- The app starts, and your old URLs still work.
- `git status` does **not** show `.env`.

> Error `Could not resolve placeholder 'JWT_SECRET'`? The app doesn't find `.env`. In IntelliJ, open Run → Edit Configurations and set the working directory to the project folder.

---

## Step 2: Register

### Why

- We save `password_hash`, never the password. If someone steals the database, they still don't have the passwords.
- BCrypt is **slow on purpose**, so trying millions of passwords takes too long.
- The column can be empty, because your old users have no password.
- `RegisterRequest` has **no role**. If it had one, anybody could register as ADMIN. That's why we don't reuse `UserRequest`.
- The email is saved in lowercase, so `Ali@x.com` and `ali@x.com` are the same account.

### Add

**`src/main/resources/db/migration/V23__add_password_to_users.sql`**

```sql
ALTER TABLE users ADD COLUMN password_hash varchar(255);

-- Ali@x.com and ali@x.com must be the same account
UPDATE users SET email = lower(email);
```

If this migration fails with "duplicate key", you have two users with the same email in different letters (`Ali@` and `ali@`). Change one of them, and start again.

**`user/User.java`**: add the field, its getter and setter, and **change** `setEmail` (import `java.util.Locale`):

```java
// never put this field in a response
private String passwordHash;

public String getPasswordHash() {
    return passwordHash;
}
public void setPasswordHash(String passwordHash) {
    this.passwordHash = passwordHash;
}

public void setEmail(String email) {
    this.email = email.toLowerCase(Locale.ROOT);
}
```

**`auth/RegisterRequest.java`**

```java
package com.shop.ecommerce.auth;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;

public record RegisterRequest(
        @NotBlank @Size(max = 255) @Email String email,
        @NotBlank @Size(max = 255) String username,
        @Size(max = 255) String phoneNumber,
        @NotBlank @Size(min = 8, message = "must have at least 8 characters") String password
) {
    // BCrypt accepts 72 bytes maximum (a letter like "é" is 2 bytes)
    @AssertTrue(message = "password is too long")
    public boolean isPasswordShortEnough() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
```

**`auth/AuthService.java`**

```java
package com.shop.ecommerce.auth;

import com.shop.ecommerce.common.ConflictException;
import com.shop.ecommerce.user.User;
import com.shop.ecommerce.user.UserRepository;
import com.shop.ecommerce.user.UserResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email already exists");
        }
        User user = new User();
        user.setEmail(email);
        user.setUsername(request.username());
        user.setPhoneNumber(request.phoneNumber());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        return UserResponse.from(userRepository.save(user));
    }
}
```

**`auth/AuthController.java`**

```java
package com.shop.ecommerce.auth;

import com.shop.ecommerce.user.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }
}
```

### Check

`POST /api/auth/register`

```json
{ "email": "ali@shop.com", "username": "ali", "password": "password1" }
```

| Test | Expected |
|---|---|
| normal | 201, and **no password or hash** in the answer |
| same email again, or `ALI@shop.com` | 409 |
| password `abc` | 400 |
| add `"userRole": "ADMIN"` | 201, but `userRole` is still `CLIENT` |
| look in the database | `password_hash` starts with `$2a$10$` |

---

## Step 3: Create the access token

### Why

- `JwtConfig` gives Spring two tools: the **encoder** creates tokens, the **decoder** checks them. Both use the key from `.env`.
- `JwtService` decides what's inside the token: the user's id (`sub`), the role, and the dates.
- Many tutorials use the `jjwt` library and write a filter by hand. Spring can do both, so we write less security code.

### Add

**`auth/JwtConfig.java`**

```java
package com.shop.ecommerce.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
public class JwtConfig {

    private final SecretKey key;

    public JwtConfig(@Value("${app.jwt.secret}") String secret) {
        this.key = new SecretKeySpec(Base64.getDecoder().decode(secret), "HmacSHA256");
    }

    // creates tokens
    @Bean
    public JwtEncoder jwtEncoder() {
        return NimbusJwtEncoder.withSecretKey(key).algorithm(MacAlgorithm.HS256).build();
    }

    // checks tokens: signature and expiry date
    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    }
}
```

**`auth/JwtService.java`**

```java
package com.shop.ecommerce.auth;

import com.shop.ecommerce.user.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final Duration lifetime;

    public JwtService(JwtEncoder jwtEncoder, @Value("${app.jwt.access-token-minutes}") long minutes) {
        this.jwtEncoder = jwtEncoder;
        this.lifetime = Duration.ofMinutes(minutes);
    }

    public String createAccessToken(User user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getId().toString())
                .claim("role", user.getUserRole().name())
                .issuedAt(now)
                .expiresAt(now.plus(lifetime))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
```

### Check

The app starts. There is nothing to call yet.

---

## Step 4: Login, refresh, logout

### Why

- One line in `session` = one device where the user is logged in.
- We save only the **hash** of the refresh token, for the same reason as the password. Here SHA-256 is enough: the token is long and random, so nobody can guess it. A password is short, so it needs BCrypt.
- Each refresh gives a **new** refresh token, and the old one stops working.
- The repository **locks** the line, as you did for the cart. If the same token arrives twice at once, only one works.
- Wrong email and wrong password give the **same message**. If not, a stranger could find out who has an account.

### Add

**`src/main/resources/db/migration/V24__create_session.sql`**

```sql
CREATE TABLE session (
    id                 integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    created_at         timestamptz NOT NULL DEFAULT now(),
    updated_at         timestamptz NOT NULL DEFAULT now(),
    user_id            integer NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    refresh_token_hash varchar(64) NOT NULL UNIQUE,
    user_agent         varchar(500),
    ip                 varchar(45),
    expires_at         timestamptz NOT NULL,
    revoked_at         timestamptz
);

CREATE INDEX idx_session_user_id ON session (user_id);
```

**`session/Session.java`**

```java
package com.shop.ecommerce.session;

import com.shop.ecommerce.common.BaseEntity;
import com.shop.ecommerce.user.User;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "session")
public class Session extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, unique = true)
    private String refreshTokenHash;

    private String userAgent;

    private String ip;

    @Column(nullable = false)
    private Instant expiresAt;

    private Instant revokedAt;

    public User getUser() {
        return user;
    }
    public void setUser(User user) {
        this.user = user;
    }
    public String getRefreshTokenHash() {
        return refreshTokenHash;
    }
    public void setRefreshTokenHash(String refreshTokenHash) {
        this.refreshTokenHash = refreshTokenHash;
    }
    public String getUserAgent() {
        return userAgent;
    }
    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }
    public String getIp() {
        return ip;
    }
    public void setIp(String ip) {
        this.ip = ip;
    }
    public Instant getExpiresAt() {
        return expiresAt;
    }
    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
    public Instant getRevokedAt() {
        return revokedAt;
    }
    public void setRevokedAt(Instant revokedAt) {
        this.revokedAt = revokedAt;
    }
}
```

**`session/SessionRepository.java`**

```java
package com.shop.ecommerce.session;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<Session, Integer> {

    // locked, so the same refresh token can't be used twice at the same time
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Session s where s.refreshTokenHash = :hash")
    Optional<Session> findAndLockByHash(String hash);

    List<Session> findByUserIdAndRevokedAtIsNullAndExpiresAtAfterOrderByIdDesc(Integer userId, Instant now);

    Optional<Session> findByIdAndUserId(Integer id, Integer userId);
}
```

**`session/SessionResponse.java`**

```java
package com.shop.ecommerce.session;

import java.time.Instant;

public record SessionResponse(
        Integer id,
        String userAgent,
        String ip,
        Instant createdAt,
        Instant lastUsedAt
) {
    public static SessionResponse from(Session session) {
        return new SessionResponse(
                session.getId(),
                session.getUserAgent(),
                session.getIp(),
                session.getCreatedAt(),
                session.getUpdatedAt()
        );
    }
}
```

**`session/SessionService.java`**

```java
package com.shop.ecommerce.session;

import com.shop.ecommerce.common.NotFoundException;
import com.shop.ecommerce.common.UnauthorizedException;
import com.shop.ecommerce.user.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class SessionService {

    // what renew() gives back: the user, and their new refresh token
    public record Renewed(User user, String refreshToken) {
    }

    private final SessionRepository sessionRepository;
    private final Duration lifetime;
    private final SecureRandom random = new SecureRandom();

    public SessionService(SessionRepository sessionRepository,
                          @Value("${app.refresh-token-days}") long days) {
        this.sessionRepository = sessionRepository;
        this.lifetime = Duration.ofDays(days);
    }

    // login
    @Transactional
    public String open(User user, String userAgent, String ip) {
        String token = newToken();
        Session session = new Session();
        session.setUser(user);
        session.setRefreshTokenHash(hash(token));
        session.setUserAgent(shorten(userAgent));
        session.setIp(ip);
        session.setExpiresAt(Instant.now().plus(lifetime));
        sessionRepository.save(session);
        return token;
    }

    // refresh: the old token stops working, a new one replaces it
    @Transactional
    public Renewed renew(String token) {
        Session session = sessionRepository.findAndLockByHash(hash(token))
                .filter(s -> s.getRevokedAt() == null)
                .filter(s -> s.getExpiresAt().isAfter(Instant.now()))
                .filter(s -> s.getUser().isActive())
                .orElseThrow(() -> new UnauthorizedException("Please log in again"));
        String newToken = newToken();
        session.setRefreshTokenHash(hash(newToken));
        session.setExpiresAt(Instant.now().plus(lifetime));
        return new Renewed(session.getUser(), newToken);
    }

    // logout
    @Transactional
    public void close(String token) {
        sessionRepository.findAndLockByHash(hash(token)).ifPresent(this::revoke);
    }

    // "my devices"
    public List<SessionResponse> findActive(Integer userId) {
        return sessionRepository
                .findByUserIdAndRevokedAtIsNullAndExpiresAtAfterOrderByIdDesc(userId, Instant.now())
                .stream().map(SessionResponse::from).toList();
    }

    @Transactional
    public void closeOne(Integer userId, Integer id) {
        revoke(sessionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Session not found: " + id)));
    }

    private void revoke(Session session) {
        if (session.getRevokedAt() == null) {
            session.setRevokedAt(Instant.now());
        }
    }

    private String newToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String token) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private String shorten(String userAgent) {
        return userAgent == null || userAgent.length() <= 500 ? userAgent : userAgent.substring(0, 500);
    }
}
```

**`common/UnauthorizedException.java`**

```java
package com.shop.ecommerce.common;

public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
```

**`common/GlobalExceptionHandler.java`**, add:

```java
@ExceptionHandler(UnauthorizedException.class)
public ProblemDetail unauthorized(UnauthorizedException e){
    return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,e.getMessage());
}
```

**`auth/LoginRequest.java`**

```java
package com.shop.ecommerce.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank String email,
        @NotBlank String password
) {
}
```

**`auth/RefreshRequest.java`**

```java
package com.shop.ecommerce.auth;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(@NotBlank String refreshToken) {
}
```

**`auth/TokenResponse.java`**

```java
package com.shop.ecommerce.auth;

public record TokenResponse(String accessToken, String refreshToken) {
}
```

Now the complete `AuthService` and `AuthController`. They **replace** the ones from step 2:

**`auth/AuthService.java`**

```java
package com.shop.ecommerce.auth;

import com.shop.ecommerce.common.ConflictException;
import com.shop.ecommerce.common.UnauthorizedException;
import com.shop.ecommerce.session.SessionService;
import com.shop.ecommerce.user.User;
import com.shop.ecommerce.user.UserRepository;
import com.shop.ecommerce.user.UserResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SessionService sessionService;
    private final String fakeHash;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, SessionService sessionService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.sessionService = sessionService;
        this.fakeHash = passwordEncoder.encode("nobody has this password");
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email already exists");
        }
        User user = new User();
        user.setEmail(email);
        user.setUsername(request.username());
        user.setPhoneNumber(request.phoneNumber());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public TokenResponse login(LoginRequest request, String userAgent, String ip) {
        User user = userRepository.findByEmail(request.email().toLowerCase(Locale.ROOT)).orElse(null);

        // unknown email: check a fake hash, so the answer takes the same time
        String hash = user == null || user.getPasswordHash() == null ? fakeHash : user.getPasswordHash();
        boolean passwordOk = passwordEncoder.matches(request.password(), hash);

        if (user == null || user.getPasswordHash() == null || !passwordOk || !user.isActive()) {
            throw new UnauthorizedException("Wrong email or password");
        }
        String refreshToken = sessionService.open(user, userAgent, ip);
        return new TokenResponse(jwtService.createAccessToken(user), refreshToken);
    }

    @Transactional
    public TokenResponse refresh(RefreshRequest request) {
        SessionService.Renewed renewed = sessionService.renew(request.refreshToken());
        return new TokenResponse(jwtService.createAccessToken(renewed.user()), renewed.refreshToken());
    }

    @Transactional
    public void logout(RefreshRequest request) {
        sessionService.close(request.refreshToken());
    }
}
```

**`auth/AuthController.java`**

```java
package com.shop.ecommerce.auth;

import com.shop.ecommerce.user.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request,
                               @RequestHeader(value = "User-Agent", required = false) String userAgent,
                               HttpServletRequest http) {
        return authService.login(request, userAgent, http.getRemoteAddr());
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshRequest request) {
        authService.logout(request);
    }
}
```

### Check

`POST /api/auth/login`

```json
{ "email": "ali@shop.com", "password": "password1" }
```

`POST /api/auth/refresh` and `POST /api/auth/logout`

```json
{ "refreshToken": "paste it here" }
```

| Test | Expected |
|---|---|
| correct login | 200 with two tokens |
| wrong password | 401 "Wrong email or password" |
| email that doesn't exist | 401, the same message |
| refresh | 200 with two **new** tokens |
| refresh again with the **old** token | 401 "Please log in again" |
| logout, then refresh | 204, then 401 |
| user with `active = false` | login and refresh give 401 |

---

## Step 5: Close the doors

### Why

Until now anybody can call `/api/admin/**`. Now we decide who can open what:

| URL | Who |
|---|---|
| `/api/auth/**` | everyone |
| `GET` products, category tree, tags, sliders, shipping methods | everyone |
| `GET /api/admin/users/**` | ADMIN, SUPERADMIN |
| changing `/api/admin/users/**` | only SUPERADMIN |
| the rest of `/api/admin/**` | ADMIN, SUPERADMIN |
| everything else | any logged-in user |

- **The order matters**: Spring uses the first line that matches.
- Why only SUPERADMIN for users? `UserRequest` accepts `userRole`, so an ADMIN could make themselves SUPERADMIN.
- The last line closes everything we forgot. A forgotten URL gives 401, which is better than an open door.

### Add

This version **replaces** the one from step 1:

**`auth/SecurityConfig.java`**

```java
package com.shop.ecommerce.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // everyone
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/products/**",
                                "/api/categories/tree",
                                "/api/tags",
                                "/api/sliders",
                                "/api/shipping-methods").permitAll()
                        // admins can read the users, only a SUPERADMIN can change them
                        .requestMatchers(HttpMethod.GET, "/api/admin/users/**").hasAnyRole("ADMIN", "SUPERADMIN")
                        .requestMatchers("/api/admin/users/**").hasRole("SUPERADMIN")
                        .requestMatchers("/api/admin/**").hasAnyRole("ADMIN", "SUPERADMIN")
                        // the rest: any logged-in user
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }

    // "role": "ADMIN" in the token becomes ROLE_ADMIN, the name that hasRole("ADMIN") looks for
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("role");
        roles.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);
        return converter;
    }
}
```

You can't create the first SUPERADMIN with the API, and that's good. Register a normal user, then run this in the database:

```sql
UPDATE users SET user_role = 'SUPERADMIN' WHERE email = 'ali@shop.com';
```

Then **log in again**: the role is written inside the token, so the old token still says CLIENT.

### Check

In Postman, use Authorization → Bearer Token, and paste the **access** token.

| Test | Expected |
|---|---|
| `GET /api/products` without a token | 200 |
| `GET /api/admin/coupons` without a token | 401 |
| the same with a CLIENT token | 403 |
| the same with an ADMIN or SUPERADMIN token | 200 |
| ADMIN does `PUT /api/admin/users/1` | 403 |

> With a wrong or expired token, even a public URL gives 401. So send **no** token to `/login` and `/refresh`.

> An access token still works for about one minute after its end. Spring allows this in case two clocks are a little different.

**Don't stop here.** `/api/users/{userId}/...` now needs a login, but Ali can still write the id of Sami and see Sami's orders. Step 6 fixes that.

---

## Step 6: `/me` instead of `/users/{userId}`

### Why

The user must not tell us who they are in the URL, because they can lie. We read the id from the token, which they can't change. Your services already check the `userId`, so **you only change controllers**.

### Add

**`auth/CurrentUserId.java`**

```java
package com.shop.ecommerce.auth;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// gives the id of the logged-in user, read from the token
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@AuthenticationPrincipal(expression = "T(Integer).valueOf(subject)", errorOnInvalidType = true)
public @interface CurrentUserId {
}
```

It means: "take the `subject` of the token, and make it an Integer".

Now change these 5 controllers. In each one, the **customer** methods only:

| Controller | Old URL | New URL |
|---|---|---|
| `CartController` | `/api/users/{userId}/cart/items` | `/api/me/cart/items` |
| `OrderController` | `/api/users/{userId}/orders` | `/api/me/orders` |
| `OrderStatusEventController` | `/users/{userId}/orders/{orderId}/status` | `/me/orders/{orderId}/status` |
| `PaymentController` | `/users/{userId}/orders/{orderId}/payment` | `/me/orders/{orderId}/payment` |
| `ReviewController` (4 methods) | `/users/{userId}/products/{productId}/review` | `/me/products/{productId}/review` |

And the parameter, everywhere in these methods:

```java
// before
public List<OrderResponse> findAll(@PathVariable Integer userId)

// after
public List<OrderResponse> findAll(@CurrentUserId Integer userId)
```

Don't change the admin methods, and keep `@PathVariable` on `orderId`, `productId`, `skuId` and `id`.

**Addresses:** today only an admin can add an address, so a customer couldn't order. Keep `AddressController` for admins, and add this one. It uses the same service:

**`address/MyAddressController.java`**

```java
package com.shop.ecommerce.address;


import com.shop.ecommerce.auth.CurrentUserId;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/me/addresses")
public class MyAddressController {
    private  final AddressService addressService;
    public MyAddressController(AddressService addressService) {
        this.addressService = addressService;
    }
    @GetMapping
    public List<AddressResponse> findAll(@CurrentUserId Integer userId) {
        return addressService.findAll(userId);
    }
    @GetMapping("/{id}")
    public AddressResponse findById(@CurrentUserId Integer userId, @PathVariable Integer id) {
        return addressService.findById(userId, id);
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AddressResponse create(@CurrentUserId Integer userId, @Valid @RequestBody AddressRequest request) {
        return addressService.create(userId, request);
    }

    @PutMapping("/{id}")
    public AddressResponse update(@CurrentUserId Integer userId, @PathVariable Integer id,
                                  @Valid @RequestBody AddressRequest request) {
        return addressService.update(userId, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@CurrentUserId Integer userId, @PathVariable Integer id) {
        addressService.delete(userId, id);
    }


}
```

**My profile** and **my devices**:

**`user/MeController.java`**

```java
package com.shop.ecommerce.user;

import com.shop.ecommerce.auth.CurrentUserId;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
public class MeController {

    private final UserService userService;

    public MeController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public UserResponse me(@CurrentUserId Integer userId) {
        return userService.findById(userId);
    }
}
```

**`session/SessionController.java`**

```java
package com.shop.ecommerce.session;

import com.shop.ecommerce.auth.CurrentUserId;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/me/sessions")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping
    public List<SessionResponse> findAll(@CurrentUserId Integer userId) {
        return sessionService.findActive(userId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void close(@CurrentUserId Integer userId, @PathVariable Integer id) {
        sessionService.closeOne(userId, id);
    }
}
```

### Check

Register two users, Ali and Sami, and log in with both.

| Test | Expected |
|---|---|
| `GET /api/me` with Ali's token | Ali |
| `GET /api/me` without a token | 401 |
| Ali creates an address, Sami does `GET /api/me/addresses/{id}` with its id | 404 |
| the old URL `/api/users/1/orders` | 404 |
| `GET /api/me/sessions` | Ali's devices |
| Sami does `DELETE /api/me/sessions/{id}` with Ali's id | 404 |
| as Ali: add to cart, then buy | 201, as before |

---

## Good to know

- **Changing a role or deactivating a user** isn't immediate: their access token works until it ends (15 minutes maximum).
- **Old users without a password** can't log in. For now, use new test users.
- **If `.env` is ever on GitHub**, create a new key. All access tokens stop working, and users get new ones with their refresh token.

## Later, not now

| What | When |
|---|---|
| Forgot password, and a real email check | when the app can send emails |
| Limit the number of login tries | before the app goes online |
| HTTPS | before the app goes online |
| CORS, and the refresh token in an `HttpOnly` cookie | when you build the frontend |

## Can you explain it?

If you can answer these without looking, you understand auth:

1. What does `SecurityFilterChain` do?
2. What's the difference between 401 and 403?
3. Why do we save a hash and not the password?
4. Can someone read a JWT? Can they change it?
5. Why are there two tokens?
6. Why does `RegisterRequest` have no role?
7. Why is `/me` safer than `/users/{userId}`?
