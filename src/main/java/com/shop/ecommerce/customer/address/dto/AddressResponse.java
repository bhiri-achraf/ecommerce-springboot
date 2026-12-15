package com.shop.ecommerce.customer.address.dto;

import com.shop.ecommerce.customer.address.entity.Address;

public record AddressResponse(
        long id,
        long userId,
        String label,
        String fullName,
        String phone,
        String line1,
        String line2,
        String city,
        String governorate,
        String zipCode,
        String country,
        boolean defaultAddress

) {
    public static AddressResponse from(Address address) {
        return new AddressResponse(
                address.getId(),
                address.getUser().getId(),
                address.getLabel(),
                address.getFullName(),
                address.getPhone(),
                address.getLine1(),
                address.getLine2(),
                address.getCity(),
                address.getGovernorate(),
                address.getZipCode(),
                address.getCountry(),
                address.isDefaultAddress()
        );
    }

}
