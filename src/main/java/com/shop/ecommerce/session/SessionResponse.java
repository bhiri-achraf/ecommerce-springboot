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