package com.shop.ecommerce.sales.cart.service;

import com.shop.ecommerce.catalog.product.entity.ProductStatus;
import com.shop.ecommerce.catalog.sku.entity.Sku;
import com.shop.ecommerce.catalog.sku.repository.SkuRepository;
import com.shop.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.common.exception.NotFoundException;
import com.shop.ecommerce.content.media.entity.Media;
import com.shop.ecommerce.content.media.entity.MediaKind;
import com.shop.ecommerce.content.media.repository.MediaRepository;
import com.shop.ecommerce.customer.user.entity.User;
import com.shop.ecommerce.customer.user.repository.UserRepository;
import com.shop.ecommerce.sales.cart.dto.CartItemRequest;
import com.shop.ecommerce.sales.cart.dto.CartItemResponse;
import com.shop.ecommerce.sales.cart.entity.Cart;
import com.shop.ecommerce.sales.cart.entity.CartItem;
import com.shop.ecommerce.sales.cart.repository.CartItemRepository;
import com.shop.ecommerce.sales.cart.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CartService {
private final CartRepository cartRepository;
private final CartItemRepository cartItemRepository;
private final UserRepository userRepository;
private final SkuRepository skuRepository;
private final MediaRepository mediaRepository;

public List<CartItemResponse> findItems(Integer userId) {
    Optional<Cart> cart = cartRepository.findByUserId(userId);
    if(cart.isEmpty()){
        return List.of();
    }
    return cartItemRepository.findByCartIdOrderByIdAsc(cart.get().getId()).stream().map(this::toResponse).toList();
}
@Transactional
    public CartItemResponse add(Integer userId, CartItemRequest cartItemRequest) {
    Cart cart = getOrCreateCart(userId);
    Sku sku = getSkuOrThrow(cartItemRequest.skuId());
    Optional<CartItem> existing = cartItemRepository.findByCartIdAndSkuId(cart.getId(), sku.getId());
    if(existing.isPresent()){
        CartItem cartItem = existing.get();
        Integer newQuantity = cartItem.getQuantity() + cartItemRequest.quantity();
        checkStock(sku,newQuantity);
        cartItem.setQuantity(newQuantity);
        return toResponse(cartItem);
    }
    checkStock(sku, cartItemRequest.quantity());
    CartItem item = new CartItem();
    item.setCart(cart);
    item.setSku(sku);
    item.setQuantity(cartItemRequest.quantity());
    return toResponse(cartItemRepository.save(item));
}
@Transactional
public void remove(Integer userId,Integer skuId){
    cartItemRepository.delete(getItemOrThrow(userId,skuId));
}
    @Transactional
    public CartItemResponse changeQuantity(Integer userId, Integer skuId, int quantity) {
        CartItem cartItem = getItemOrThrow(userId, skuId);
        checkStock(cartItem.getSku(), quantity);
        cartItem.setQuantity(quantity);
        return toResponse(cartItem);
    }

// Helpers
    private Cart getOrCreateCart(Integer userId) {
    Optional<Cart> existingCart = cartRepository.findByUserId(userId);
    if(existingCart.isPresent()){
        return existingCart.get();
    }

    Cart cart = new Cart();
    cart.setUser(getUserOrThrow(userId));
    return cartRepository.save(cart);
    }

    private User getUserOrThrow(Integer userId){
    return userRepository.findById(userId).orElseThrow(()-> new NotFoundException("user not found"));
    }
    private Sku getSkuOrThrow(Integer skuId){
    return skuRepository.findById(skuId).orElseThrow(()->new NotFoundException("Sku not found"));
    }
    private CartItem getItemOrThrow(Integer userId, Integer skuId) {
        return cartRepository.findByUserId(userId)
                .flatMap(cart -> cartItemRepository.findByCartIdAndSkuId(cart.getId(), skuId))
                .orElseThrow(() -> new NotFoundException("This SKU is not in the cart: " + skuId));
    }
    private void checkStock(Sku sku, int newQuantity) {
        if (!sku.isActive() || sku.getProduct().getStatus() != ProductStatus.ACTIVE) {
            throw new ConflictException("This item is not available: " + sku.getCode());
        }
        if (newQuantity > sku.getStockQuantity()) {
            throw new ConflictException("Not enough stock for " + sku.getCode());
        }
    }



    // the item with the first picture of its product (a cart has few items, so one query each is fine)
    private CartItemResponse toResponse(CartItem item) {
        Integer productId = item.getSku().getProduct().getId();
        String image = mediaRepository.findByProductIdInAndKindOrderByPositionAscIdAsc(List.of(productId), MediaKind.IMAGE)
                .stream().findFirst().map(Media::getUrl).orElse(null);
        return CartItemResponse.from(item, image);
    }
}
