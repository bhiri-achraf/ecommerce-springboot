package com.shop.ecommerce.attachment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AttachmentRepository extends JpaRepository<Attachment, Integer> {
    List<Attachment> findByProductIdOrderByPositionAscIdAsc(Integer productId);
    Optional<Attachment> findByIdAndProductId(Integer id, Integer productId);
}