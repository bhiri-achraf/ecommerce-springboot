package com.shop.ecommerce.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Integer> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByUserRole(UserRole role);
    List<User> findByActiveTrue();
    List<User> findByUserTypeAndActiveTrue(UserType userType);
    List<User> findByUsernameContainingIgnoreCase(String part);
    List<User> findByEmailVerifiedAtIsNull();
    List<User> findByCreatedAtAfter(Instant date);
    long countByUserRole(UserRole userRole);
    List<User> findTop5ByOrderByCreatedAtDesc();
    boolean existsByEmailAndIdNot(String email, Integer id);
    List<User> findAllByOrderByUsernameAscIdAsc();
}
