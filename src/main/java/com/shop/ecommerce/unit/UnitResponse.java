package com.shop.ecommerce.unit;

public record UnitResponse(
        Integer id , String code,String label, Integer minimalQuantity
) {

    public static UnitResponse from(Unit unit){
        return new UnitResponse(unit.getId(), unit.getCode(), unit.getLabel(), unit.getMinimalQuantity());
    }
}
