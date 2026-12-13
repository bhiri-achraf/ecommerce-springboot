package com.shop.ecommerce.media;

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

    // admin: /admin/media or /admin/media?productId=1
    @GetMapping("/admin/media")
    public List<MediaResponse> findAll(@RequestParam(required = false) Integer productId) {
        return mediaService.findAll(productId);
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
