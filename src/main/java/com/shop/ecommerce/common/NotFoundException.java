package com.shop.ecommerce.common;

public class NotFoundException extends  RuntimeException{
    public  NotFoundException(String message){
        super(message);
    }
}
