package com.shop.ecommerce.customer.address.controller;

import com.shop.ecommerce.customer.address.dto.AddressRequest;
import com.shop.ecommerce.customer.address.dto.AddressResponse;
import com.shop.ecommerce.customer.address.service.AddressService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users/{userId}/addresses")
public class AddressController {
    private  final AddressService addressService;
    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }
    @GetMapping
    public List<AddressResponse> findAll(@PathVariable  Integer userId) {
        return addressService.findAll(userId);
    }
    @GetMapping("/{id}")
    public AddressResponse findById(@PathVariable   Integer userId, @PathVariable Integer id) {
        return addressService.findById(userId, id);
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AddressResponse create(@PathVariable   Integer userId, @Valid @RequestBody AddressRequest request) {
        return addressService.create(userId, request);
    }

    @PutMapping("/{id}")
    public AddressResponse update(@PathVariable   Integer userId, @PathVariable Integer id,
                                  @Valid @RequestBody AddressRequest request) {
        return addressService.update(userId, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable   Integer userId, @PathVariable Integer id) {
        addressService.delete(userId, id);
    }


}
