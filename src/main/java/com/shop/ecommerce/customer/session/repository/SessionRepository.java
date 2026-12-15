package com.shop.ecommerce.customer.session.repository;

import com.shop.ecommerce.customer.session.entity.Session;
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