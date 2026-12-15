package com.shop.ecommerce.content.media.controller;

import com.shop.ecommerce.common.web.PageResponse;
import com.shop.ecommerce.content.media.dto.MediaRequest;
import com.shop.ecommerce.content.media.dto.MediaResponse;
import com.shop.ecommerce.content.media.dto.MediaStats;
import com.shop.ecommerce.content.media.entity.MediaKind;
import com.shop.ecommerce.content.media.service.MediaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class MediaController {

    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    // customers
    @GetMapping("/products/{slug}/media")
    public List<MediaResponse> findPublic(@PathVariable String slug) {
        return mediaService.findPublic(slug);
    }

    // admin: /admin/media?productId=1&kind=IMAGE&search=front&page=0&size=10&sort=createdAt,desc
    @GetMapping("/admin/media")
    public PageResponse<MediaResponse> findAll(@RequestParam(required = false) Integer productId,
                                               @RequestParam(required = false) MediaKind kind,
                                               @RequestParam(defaultValue = "") String search,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "10") int size,
                                               @RequestParam(required = false) String sort) {
        return mediaService.findAdmin(productId, kind, search, page, size, sort);
    }

    @GetMapping("/admin/media/stats")
    public MediaStats stats() {
        return mediaService.stats();
    }

    @GetMapping("/admin/media/{id}")
    public MediaResponse findById(@PathVariable Integer id) {
        return mediaService.findById(id);
    }

    @PostMapping("/admin/media")
    @ResponseStatus(HttpStatus.CREATED)
    public MediaResponse create(@Valid @RequestBody MediaRequest request) {
        return mediaService.create(request);
    }

    @PutMapping("/admin/media/{id}")
    public MediaResponse update(@PathVariable Integer id, @Valid @RequestBody MediaRequest request) {
        return mediaService.update(id, request);
    }

    @DeleteMapping("/admin/media/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        mediaService.delete(id);
    }
}
