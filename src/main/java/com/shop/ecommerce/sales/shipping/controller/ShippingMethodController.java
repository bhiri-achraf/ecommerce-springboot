package com.shop.ecommerce.sales.shipping.controller;

import com.shop.ecommerce.sales.shipping.dto.ShippingMethodRequest;
import com.shop.ecommerce.sales.shipping.dto.ShippingMethodResponse;
import com.shop.ecommerce.sales.shipping.service.ShippingMethodService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ShippingMethodController {

    private final ShippingMethodService shippingMethodService;
    public ShippingMethodController(ShippingMethodService shippingMethodService) {
        this.shippingMethodService = shippingMethodService;
    }
    @GetMapping("/shipping-methods")
    public List<ShippingMethodResponse> findVisible(){return shippingMethodService.findVisible();}

    @GetMapping("/admin/shipping-methods")
    public List<ShippingMethodResponse> findAll(){return shippingMethodService.findAll();}

    @GetMapping("/admin/shipping-methods/{id}")
    public ShippingMethodResponse findById(@PathVariable Integer id){return shippingMethodService.findById(id);}

    @PostMapping("/admin/shipping-methods")
    @ResponseStatus(HttpStatus.CREATED)
    public ShippingMethodResponse create(@Valid @RequestBody ShippingMethodRequest shippingMethodRequest){
        return shippingMethodService.create(shippingMethodRequest);
    }
    @PutMapping("/admin/shipping-methods/{id}")
    public ShippingMethodResponse update(@PathVariable Integer id, @Valid @RequestBody ShippingMethodRequest shippingMethodRequest){
        return shippingMethodService.update(id, shippingMethodRequest);
    }
    @DeleteMapping("/admin/shipping-methods/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable  Integer id){
        shippingMethodService.delete(id);
    }
}
