package com.shop.ecommerce.config;

import com.shop.ecommerce.customer.user.entity.User;
import com.shop.ecommerce.customer.user.entity.UserRole;
import com.shop.ecommerce.customer.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

// FOR YOUR COMPUTER ONLY: creates 2 admin accounts with easy passwords when the app starts.
// It runs only when "app.dev-users=true" is in your .env, which never goes to GitHub.
// Never turn it on for a real server: everybody would know these passwords.
@Component
@ConditionalOnBooleanProperty("app.dev-users")
public class DevUserSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DevUserSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DevUserSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        save("topAdmin@topAdmin.com", "topAdmin", "topAdmin", UserRole.SUPERADMIN);
        save("admin@admin.com", "admin", "admin", UserRole.ADMIN);
        log.warn("Dev users are ON: topAdmin@topAdmin.com and admin@admin.com have easy passwords");
    }

    // creates the account, or puts back its password and role if it already exists
    private void save(String email, String username, String password, UserRole role) {
        User user = userRepository.findByEmail(email.toLowerCase(Locale.ROOT)).orElseGet(User::new);
        if (user.getId() == null) {
            user.setEmail(email);
            user.setUsername(username);
        }
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setUserRole(role);
        user.setActive(true);
        userRepository.save(user);
    }
}
