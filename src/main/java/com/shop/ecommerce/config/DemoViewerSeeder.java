package com.shop.ecommerce.config;

import com.shop.ecommerce.customer.user.entity.User;
import com.shop.ecommerce.customer.user.entity.UserRole;
import com.shop.ecommerce.customer.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// The public demo account: demo@demo.com / demo1234, role VIEWER (read-only).
// Its password is shown on the back-office login page on purpose: SecurityConfig refuses all its changes.
// Turned on with app.demo-viewer=true (APP_DEMO_VIEWER=true on the server).
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnBooleanProperty("app.demo-viewer")
public class DemoViewerSeeder implements ApplicationRunner {

    static final String EMAIL = "demo@demo.com";
    static final String PASSWORD = "demo1234";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        User user = userRepository.findByEmail(EMAIL).orElseGet(User::new);
        if (user.getId() == null) {
            user.setEmail(EMAIL);
            user.setUsername("Demo visitor");
        }
        // put the password and role back each start, in case someone changed them
        user.setPasswordHash(passwordEncoder.encode(PASSWORD));
        user.setUserRole(UserRole.VIEWER);
        user.setActive(true);
        userRepository.save(user);
        log.info("Demo viewer account is ready: {}", EMAIL);
    }
}
