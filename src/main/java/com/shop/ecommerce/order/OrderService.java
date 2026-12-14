package com.shop.ecommerce.order;

import com.shop.ecommerce.address.Address;
import com.shop.ecommerce.address.AddressRepository;
import com.shop.ecommerce.cart.Cart;
import com.shop.ecommerce.cart.CartItem;
import com.shop.ecommerce.cart.CartItemRepository;
import com.shop.ecommerce.cart.CartRepository;
import com.shop.ecommerce.common.ConflictException;
import com.shop.ecommerce.common.NotFoundException;
import com.shop.ecommerce.product.ProductStatus;
import com.shop.ecommerce.shippingMethod.ShippingMethod;
import com.shop.ecommerce.shippingMethod.ShippingMethodRespository;
import com.shop.ecommerce.sku.Sku;
import com.shop.ecommerce.sku.SkuRepository;
import com.shop.ecommerce.sku.SkuResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final AddressRepository addressRepository;
    private final ShippingMethodRespository shippingMethodRepository;
    private final SkuRepository skuRepository;

    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        CartRepository cartRepository,
                        CartItemRepository cartItemRepository,
                        AddressRepository addressRepository,
                        ShippingMethodRespository shippingMethodRepository,
                        SkuRepository skuRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.addressRepository = addressRepository;
        this.shippingMethodRepository = shippingMethodRepository;
        this.skuRepository = skuRepository;
    }

    // page: my orders
    public List<OrderResponse> findAll(Integer userId) {
        return orderRepository.findByUserIdOrderByIdDesc(userId)
                .stream().map(this::toResponse).toList();
    }

    // page: one order
    public OrderResponse findById(Integer userId, Integer id) {
        Order order = orderRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + id));
        return toResponse(order);
    }

    // button: buy
    @Transactional
    public OrderResponse buy(Integer userId, OrderRequest request) {
        // 1. find the cart, the address and the delivery method
        Cart cart = cartRepository.findAndLockByUserId(userId)
                .orElseThrow(() -> new ConflictException("The cart is empty"));
        List<CartItem> cartItems = cartItemRepository.findByCartIdOrderBySkuIdAsc(cart.getId());
        if (cartItems.isEmpty()) {
            throw new ConflictException("The cart is empty");
        }
        Address address = getAddressOrThrow(userId, request.addressId());
        ShippingMethod shippingMethod = getShippingMethodOrThrow(request.shippingMethodId());

        // 2. start the order
        Order order = new Order();
        order.setReference(newReference());
        order.setUser(cart.getUser());
        order.setCustomerEmail(cart.getUser().getEmail());
        copyAddress(order, address);

        // 3. each cart item: take the stock, copy it, add up the money
        long subtotalHt = 0;
        long discountTotal = 0;
        long itemsTtc = 0;
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            Sku sku = cartItem.getSku();
            int quantity = cartItem.getQuantity();
            takeStock(sku, quantity);

            OrderItem orderItem = toOrderItem(order, sku, quantity);
            orderItems.add(orderItem);

            subtotalHt += sku.getPriceHt() * quantity;
            discountTotal += discountHt(sku) * quantity;
            itemsTtc += orderItem.getLineTotalTtc();
        }

        // 4. the totals
        long shippingPrice = shippingPrice(shippingMethod, itemsTtc);
        order.setSubtotalHt(subtotalHt);
        order.setDiscountTotal(discountTotal);
        order.setTvaTotal(itemsTtc - (subtotalHt - discountTotal));
        order.setShippingMethod(shippingMethod);
        order.setShippingPrice(shippingPrice);
        order.setGrandTotal(itemsTtc + shippingPrice);

        // 5. save the order, then empty the cart
        orderRepository.save(order);
        orderItemRepository.saveAll(orderItems);
        cartItemRepository.deleteAll(cartItems);
        return OrderResponse.from(order, orderItems);
    }

    // ---- helpers ----

    private OrderResponse toResponse(Order order) {
        return OrderResponse.from(order, orderItemRepository.findByOrderIdOrderByIdAsc(order.getId()));
    }

    private void takeStock(Sku sku, int quantity) {
        if (!sku.isActive() || !sku.isAllowOrder() || sku.getProduct().getStatus() != ProductStatus.ACTIVE) {
            throw new ConflictException("This item is not available: " + sku.getCode());
        }
        if (skuRepository.takeStock(sku.getId(), quantity) == 0) {
            throw new ConflictException("Not enough stock for " + sku.getCode());
        }
    }

    private OrderItem toOrderItem(Order order, Sku sku, int quantity) {
        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setSku(sku);
        item.setLabel(sku.getProduct().getLabel());
        item.setSkuCode(sku.getCode());
        item.setUnitPriceHt(sku.getPriceHt());
        item.setTvaRate(sku.getTvaRate());
        item.setDiscountRate(sku.getDiscountRate());
        item.setQuantity(quantity);
        item.setLineTotalTtc(SkuResponse.priceTtc(sku) * quantity);
        return item;
    }

    private void copyAddress(Order order, Address address) {
        order.setShipFullName(address.getFullName());
        order.setShipPhone(address.getPhone());
        order.setShipLine1(address.getLine1());
        order.setShipLine2(address.getLine2());
        order.setShipCity(address.getCity());
        order.setShipGovernorate(address.getGovernorate());
        order.setShipZipCode(address.getZipCode());
        order.setShipCountry(address.getCountry());
    }

    // the discount on one piece, in millimes
    private long discountHt(Sku sku) {
        if (sku.getDiscountRate() == null) {
            return 0;
        }
        return BigDecimal.valueOf(sku.getPriceHt())
                .multiply(sku.getDiscountRate())
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)
                .longValueExact();
    }

    private long shippingPrice(ShippingMethod method, long itemsTtc) {
        if (method.getFreeAbove() != null && itemsTtc >= method.getFreeAbove()) {
            return 0;
        }
        return method.getPrice();
    }

    // e.g. BR-2026-7F3A9C1E
    private String newReference() {
        String random = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "BR-" + Year.now() + "-" + random;
    }

    private Address getAddressOrThrow(Integer userId, Integer addressId) {
        return addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new NotFoundException("Address not found: " + addressId));
    }

    private ShippingMethod getShippingMethodOrThrow(Integer id) {
        return shippingMethodRepository.findById(id)
                .filter(ShippingMethod::isActive)
                .orElseThrow(() -> new NotFoundException("Shipping method not found: " + id));
    }
}