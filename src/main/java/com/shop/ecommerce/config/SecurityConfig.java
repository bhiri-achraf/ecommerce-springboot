package com.shop.ecommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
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
                        // the VIEWER (public demo account) reads everything an admin reads, and changes nothing
                        .requestMatchers(HttpMethod.GET, "/api/admin/**").hasAnyRole("VIEWER", "ADMIN", "SUPERADMIN")
                        // only a SUPERADMIN can change the users
                        .requestMatchers("/api/admin/users/**").hasRole("SUPERADMIN")
                        .requestMatchers("/api/admin/**").hasAnyRole("ADMIN", "SUPERADMIN")
                        // the rest: any logged-in user, but a VIEWER only reads (no cart, no order, no review)
                        // all visitors share the demo account: its sessions are the IPs of other people
                        .requestMatchers("/api/me/sessions/**").access(loggedInButNotViewer())
                        .requestMatchers(HttpMethod.GET, "/**").authenticated()
                        .anyRequest().access(loggedInButNotViewer()))
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }

    private static AuthorizationManager<RequestAuthorizationContext> loggedInButNotViewer() {
        return (authentication, context) -> {
            var auth = authentication.get();
            boolean loggedIn = auth != null && auth.isAuthenticated()
                    && !(auth instanceof AnonymousAuthenticationToken);
            boolean viewer = loggedIn && auth.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_VIEWER".equals(a.getAuthority()));
            return new AuthorizationDecision(loggedIn && !viewer);
        };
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