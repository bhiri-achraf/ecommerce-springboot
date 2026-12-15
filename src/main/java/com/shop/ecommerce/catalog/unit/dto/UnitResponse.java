package com.shop.ecommerce.catalog.unit.dto;

import com.shop.ecommerce.catalog.unit.entity.Unit;

public record UnitResponse(
        Integer id , String code,String label, Integer minimalQuantity
) {

    public static UnitResponse from(Unit unit){
        return new UnitResponse(unit.getId(), unit.getCode(), unit.getLabel(), unit.getMinimalQuantity());
    }
}
