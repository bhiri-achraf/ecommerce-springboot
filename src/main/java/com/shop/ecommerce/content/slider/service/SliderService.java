package com.shop.ecommerce.content.slider.service;

import com.shop.ecommerce.common.exception.NotFoundException;
import com.shop.ecommerce.content.slider.dto.SlideResponse;
import com.shop.ecommerce.content.slider.dto.SliderRequest;
import com.shop.ecommerce.content.slider.entity.Slider;
import com.shop.ecommerce.content.slider.repository.SliderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SliderService {
    private final SliderRepository sliderRepository;
    public SliderService(SliderRepository sliderRepository) {
        this.sliderRepository = sliderRepository;
    }

    // admin: all sliders
    public List<SlideResponse> findAll(){
        return sliderRepository.findAllByOrderByPositionAsc().stream().map(SlideResponse::from).toList();
    }

    // home page: only the visible ones
    public List<SlideResponse> findVisible(){
        return sliderRepository.findByVisibleTrueOrderByPositionAscIdAsc().stream().map(SlideResponse::from).toList();
    }

    public SlideResponse findById(Integer id){
        return SlideResponse.from(getOrThrow(id));
    }

    // new -> fill -> save
    @Transactional
    public SlideResponse create(SliderRequest sliderRequest){
        Slider slider = new Slider();
        apply(slider,sliderRequest);
        return SlideResponse.from(sliderRepository.save(slider));
    }

    // find it -> fill (saved automatically)
    @Transactional
    public SlideResponse update(Integer id, SliderRequest sliderRequest){
        Slider slider = getOrThrow(id);
        apply(slider,sliderRequest);
        return SlideResponse.from(slider);
    }

    @Transactional
    public void delete(Integer id){
        sliderRepository.delete(getOrThrow(id));
    }

    // copies every field from the request into the slider
    private void apply(Slider slider, SliderRequest sliderRequest){
        slider.setTitle(sliderRequest.title());
        slider.setDescription(sliderRequest.description());
        slider.setImageUrl(sliderRequest.imageUrl());
        slider.setLinkUrl(sliderRequest.linkUrl());
        slider.setPosition(sliderRequest.position() == null ? 0 : sliderRequest.position());
        slider.setVisible(sliderRequest.visible() == null || sliderRequest.visible());
    }

    private Slider getOrThrow(Integer id){
        return sliderRepository.findById(id)
                .orElseThrow(()->new NotFoundException("Slider not found: " + id));
    }
}
