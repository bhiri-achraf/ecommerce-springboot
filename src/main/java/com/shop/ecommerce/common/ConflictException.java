package com.shop.ecommerce.common;

public class ConflictException extends RuntimeException {
    public ConflictException(String message){
        super(message);
    }
}
