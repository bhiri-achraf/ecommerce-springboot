package com.shop.ecommerce.content.slider.controller;

import com.shop.ecommerce.content.slider.dto.SlideResponse;
import com.shop.ecommerce.content.slider.dto.SliderRequest;
import com.shop.ecommerce.content.slider.service.SliderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SliderController {

    private final SliderService sliderService;

    public SliderController(SliderService sliderService) {
        this.sliderService = sliderService;
    }

    @GetMapping("/sliders")
    public List<SlideResponse> findVisible() {
        return sliderService.findVisible();
    }

    @GetMapping("/admin/sliders")
    public List<SlideResponse> findAll() {
        return sliderService.findAll();
    }

    @GetMapping("/admin/sliders/{id}")
    public SlideResponse findById(@PathVariable Integer id) {
        return sliderService.findById(id);
    }

    @PostMapping("/admin/sliders")
    @ResponseStatus(HttpStatus.CREATED)
    public SlideResponse create(@Valid @RequestBody SliderRequest request) {
        return sliderService.create(request);
    }

    @PutMapping("/admin/sliders/{id}")
    public SlideResponse update(@PathVariable Integer id, @Valid @RequestBody SliderRequest request) {
        return sliderService.update(id, request);
    }

    @DeleteMapping("/admin/sliders/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        sliderService.delete(id);
    }
}
