package com.shop.ecommerce.sales.cart.controller;

import com.shop.ecommerce.auth.security.CurrentUserId;
import com.shop.ecommerce.sales.cart.dto.CartItemRequest;
import com.shop.ecommerce.sales.cart.dto.CartItemResponse;
import com.shop.ecommerce.sales.cart.dto.CartQuantityRequest;
import com.shop.ecommerce.sales.cart.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/me/{userId}/cart/items")

public class CartController {
    private  final CartService cartService;
    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public List<CartItemResponse> getCartItems(@CurrentUserId Integer userId) {
       return cartService.findItems(userId);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CartItemResponse createCartItem(@CurrentUserId  Integer userId,@Valid @RequestBody CartItemRequest cartItemRequest) {
        return cartService.add(userId,cartItemRequest);
    }

    @PutMapping("/{skuId}")
    public CartItemResponse changeQuantity(@CurrentUserId  Integer userId,
                                           @PathVariable Integer skuId,
                                           @Valid @RequestBody CartQuantityRequest request) {
        return cartService.changeQuantity(userId, skuId, request.quantity());
    }

    @DeleteMapping("/{skuId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCartItem(@CurrentUserId  Integer userId,@PathVariable Integer skuId) {
         cartService.remove(userId,skuId);
    }

}
