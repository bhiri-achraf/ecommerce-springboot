package com.shop.ecommerce.catalog.tag.controller;

import com.shop.ecommerce.catalog.tag.dto.TagRequest;
import com.shop.ecommerce.catalog.tag.dto.TagResponse;
import com.shop.ecommerce.catalog.tag.service.TagService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping("/tags")
    public List<TagResponse> findAll() {
        return tagService.findAll();
    }

    @GetMapping("/admin/tags/{id}")
    public TagResponse findById(@PathVariable Integer id) {
        return tagService.findById(id);
    }

    @PostMapping("/admin/tags")
    @ResponseStatus(HttpStatus.CREATED)
    public TagResponse create(@Valid @RequestBody TagRequest request) {
        return tagService.create(request);
    }

    @PutMapping("/admin/tags/{id}")
    public TagResponse update(@PathVariable Integer id, @Valid @RequestBody TagRequest request) {
        return tagService.update(id, request);
    }

    @DeleteMapping("/admin/tags/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        tagService.delete(id);
    }
}