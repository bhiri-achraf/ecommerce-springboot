package com.shop.ecommerce.catalog.product.controller;

import com.shop.ecommerce.catalog.product.dto.AttachmentRequest;
import com.shop.ecommerce.catalog.product.dto.AttachmentResponse;
import com.shop.ecommerce.catalog.product.service.AttachmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/products/{productId}/attachments")
public class AttachmentController {

    private final AttachmentService attachmentService;

    public AttachmentController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    @GetMapping
    public List<AttachmentResponse> findAll(@PathVariable Integer productId) {
        return attachmentService.findAll(productId);
    }

    @GetMapping("/{id}")
    public AttachmentResponse findById(@PathVariable Integer productId, @PathVariable Integer id) {
        return attachmentService.findById(productId, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AttachmentResponse create(@PathVariable Integer productId,
                                     @Valid @RequestBody AttachmentRequest request) {
        return attachmentService.create(productId, request);
    }

    @PutMapping("/{id}")
    public AttachmentResponse update(@PathVariable Integer productId,
                                     @PathVariable Integer id,
                                     @Valid @RequestBody AttachmentRequest request) {
        return attachmentService.update(productId, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer productId, @PathVariable Integer id) {
        attachmentService.delete(productId, id);
    }
}