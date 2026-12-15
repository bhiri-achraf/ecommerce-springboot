package com.shop.ecommerce.content.media.repository;

import com.shop.ecommerce.content.media.entity.Media;
import com.shop.ecommerce.content.media.entity.MediaKind;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface MediaRepository extends JpaRepository<Media, Integer> {
    List<Media> findAllByOrderByPositionAscIdAsc();

    // admin table: search the text, the address and the name of what the file belongs to
    @Query("""
            SELECT m FROM Media m
            LEFT JOIN m.product p LEFT JOIN m.category c LEFT JOIN m.attributeValue v
            WHERE (:productId IS NULL OR p.id = :productId)
              AND (:kind IS NULL OR m.kind = :kind)
              AND (LOWER(COALESCE(m.alt, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(m.url) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(p.label, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(c.label, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(v.label, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Media> adminSearch(Integer productId, MediaKind kind, String search, Pageable pageable);

    long countByKind(MediaKind kind);
    long countByProductIsNotNullAndKind(MediaKind kind);
    List<Media> findByProductIdOrderByPositionAscIdAsc(Integer productId);
    List<Media> findByProductIdInAndKindOrderByPositionAscIdAsc(Collection<Integer> productIds, MediaKind kind);
}
