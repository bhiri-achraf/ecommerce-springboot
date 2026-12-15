package com.shop.ecommerce.customer.user.repository;

import com.shop.ecommerce.customer.user.entity.User;
import com.shop.ecommerce.customer.user.entity.UserRole;
import com.shop.ecommerce.customer.user.entity.UserType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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

    // admin table: null filters mean "all"
    @Query("""
            SELECT u FROM User u
            WHERE (:role IS NULL OR u.userRole = :role)
              AND (:active IS NULL OR u.active = :active)
              AND (:verified IS NULL
                   OR (:verified = true AND u.emailVerifiedAt IS NOT NULL)
                   OR (:verified = false AND u.emailVerifiedAt IS NULL))
              AND (LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(u.phoneNumber, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(u.companyRef, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<User> adminSearch(String search, UserRole role, Boolean active, Boolean verified, Pageable pageable);

    long countByEmailVerifiedAtIsNull();
    long countByActiveFalse();
}
