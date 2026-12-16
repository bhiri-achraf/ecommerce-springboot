package com.shop.ecommerce.auth.service;

import com.shop.ecommerce.auth.dto.LoginRequest;
import com.shop.ecommerce.auth.dto.RefreshRequest;
import com.shop.ecommerce.auth.dto.RegisterRequest;
import com.shop.ecommerce.auth.dto.TokenResponse;
import com.shop.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.common.exception.ForbiddenException;
import com.shop.ecommerce.common.exception.UnauthorizedException;
import com.shop.ecommerce.customer.session.service.SessionService;
import com.shop.ecommerce.customer.user.dto.UserResponse;
import com.shop.ecommerce.customer.user.entity.User;
import com.shop.ecommerce.customer.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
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
    // false on the public demo server: nobody can create an account there
    private final boolean registrationOpen;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, SessionService sessionService,
                       @Value("${app.registration-open:false}") boolean registrationOpen) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.sessionService = sessionService;
        this.fakeHash = passwordEncoder.encode("nobody has this password");
        this.registrationOpen = registrationOpen;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (!registrationOpen) {
            throw new ForbiddenException("Registration is closed");
        }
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