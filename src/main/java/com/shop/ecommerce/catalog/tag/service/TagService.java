package com.shop.ecommerce.catalog.tag.service;

import com.shop.ecommerce.catalog.tag.dto.TagRequest;
import com.shop.ecommerce.catalog.tag.dto.TagResponse;
import com.shop.ecommerce.catalog.tag.entity.Tag;
import com.shop.ecommerce.catalog.tag.repository.TagRepository;
import com.shop.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.common.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TagService {
    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }
    public List<TagResponse> findAll(){
        return tagRepository.findAllByOrderByLabelAsc().stream().map(TagResponse::from).toList();
    }
    public TagResponse findById(Integer id) {
        return TagResponse.from(getOrThrow(id));
    }



    @Transactional
    public TagResponse create(TagRequest request){
        if(tagRepository.existsBySlug(request.slug())) {
            throw new ConflictException("Slug already used: " + request.slug());
        }
        if (tagRepository.existsByLabel(request.label())) {
            throw new ConflictException("Label already used: " + request.label());
        }
        Tag tag = new Tag();
        apply(tag,request);
        return TagResponse.from(tagRepository.save(tag));
    }

    @Transactional
    public TagResponse update(Integer id, TagRequest request) {
        Tag tag = getOrThrow(id);
        if (tagRepository.existsBySlugAndIdNot(request.slug(), id)) {
            throw new ConflictException("Slug already used: " + request.slug());
        }
        if (tagRepository.existsByLabelAndIdNot(request.label(), id)) {
            throw new ConflictException("Label already used: " + request.label());
        }
        apply(tag, request);
        return TagResponse.from(tag);
    }

    @Transactional
    public void delete(Integer id){
        Tag tag = getOrThrow(id);
        tagRepository.delete(tag);
    }

    private void apply(Tag tag, TagRequest request) {
        tag.setLabel(request.label());
        tag.setSlug(request.slug());
    }


    private Tag getOrThrow(Integer id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Tag not found: " + id));
    }
}
