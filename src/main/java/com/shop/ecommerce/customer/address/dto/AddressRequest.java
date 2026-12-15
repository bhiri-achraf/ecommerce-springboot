package com.shop.ecommerce.customer.address.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddressRequest(

        @Size(max = 255) String label,
        @NotBlank @Size(max = 255) String fullName,
        @NotBlank @Size(max = 255) String phone,
        @NotBlank @Size(max = 255) String line1,
         @Size(max = 255) String line2,
        @NotBlank @Size(max = 255) String city,
        @NotBlank @Size(max = 255) String governorate,
        @NotBlank @Size(max = 20) String zipCode,
         @Size(min = 2,max = 2) String country,
        Boolean defaultAddress


        ) {
}
