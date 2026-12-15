package com.shop.ecommerce.catalog.product.service;

import com.shop.ecommerce.catalog.product.dto.AttachmentRequest;
import com.shop.ecommerce.catalog.product.dto.AttachmentResponse;
import com.shop.ecommerce.catalog.product.entity.Attachment;
import com.shop.ecommerce.catalog.product.entity.Product;
import com.shop.ecommerce.catalog.product.repository.AttachmentRepository;
import com.shop.ecommerce.catalog.product.repository.ProductRepository;
import com.shop.ecommerce.common.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final ProductRepository productRepository;

    public AttachmentService(AttachmentRepository attachmentRepository, ProductRepository productRepository) {
        this.attachmentRepository = attachmentRepository;
        this.productRepository = productRepository;
    }

    // check the product exists -> list its attachments
    public List<AttachmentResponse> findAll(Integer productId) {
        getProductOrThrow(productId);
        return attachmentRepository.findByProductIdOrderByPositionAscIdAsc(productId)
                .stream()
                .map(AttachmentResponse::from)
                .toList();
    }

    public AttachmentResponse findById(Integer productId, Integer id) {
        return AttachmentResponse.from(getOrThrow(productId, id));
    }

    // load the product -> new attachment -> link it -> fill -> save
    @Transactional
    public AttachmentResponse create(Integer productId, AttachmentRequest request) {
        Product product = getProductOrThrow(productId);
        Attachment attachment = new Attachment();
        attachment.setProduct(product);
        apply(attachment, request);
        return AttachmentResponse.from(attachmentRepository.save(attachment));
    }

    // load the attachment -> fill (saved automatically)
    @Transactional
    public AttachmentResponse update(Integer productId, Integer id, AttachmentRequest request) {
        Attachment attachment = getOrThrow(productId, id);
        apply(attachment, request);
        return AttachmentResponse.from(attachment);
    }

    @Transactional
    public void delete(Integer productId, Integer id) {
        attachmentRepository.delete(getOrThrow(productId, id));
    }

    private void apply(Attachment attachment, AttachmentRequest request) {
        attachment.setLabel(request.label());
        attachment.setUrl(request.url());
        attachment.setExternalLink(request.externalLink());
        attachment.setPosition(request.position() == null ? 0 : request.position());
    }

    private Product getProductOrThrow(Integer productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product not found: " + productId));
    }

    // finds the attachment only if it belongs to this product
    private Attachment getOrThrow(Integer productId, Integer id) {
        return attachmentRepository.findByIdAndProductId(id, productId)
                .orElseThrow(() -> new NotFoundException("Attachment not found: " + id));
    }
}