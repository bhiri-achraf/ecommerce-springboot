package com.shop.ecommerce.customer.address.controller;

import com.shop.ecommerce.auth.security.CurrentUserId;
import com.shop.ecommerce.customer.address.dto.AddressRequest;
import com.shop.ecommerce.customer.address.dto.AddressResponse;
import com.shop.ecommerce.customer.address.service.AddressService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/me/addresses")
public class MyAddressController {
    private  final AddressService addressService;
    public MyAddressController(AddressService addressService) {
        this.addressService = addressService;
    }
    @GetMapping
    public List<AddressResponse> findAll(@CurrentUserId Integer userId) {
        return addressService.findAll(userId);
    }
    @GetMapping("/{id}")
    public AddressResponse findById(@CurrentUserId Integer userId, @PathVariable Integer id) {
        return addressService.findById(userId, id);
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AddressResponse create(@CurrentUserId Integer userId, @Valid @RequestBody AddressRequest request) {
        return addressService.create(userId, request);
    }

    @PutMapping("/{id}")
    public AddressResponse update(@CurrentUserId Integer userId, @PathVariable Integer id,
                                  @Valid @RequestBody AddressRequest request) {
        return addressService.update(userId, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@CurrentUserId Integer userId, @PathVariable Integer id) {
        addressService.delete(userId, id);
    }


}