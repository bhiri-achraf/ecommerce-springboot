package com.shop.ecommerce.sales.order.service;

import com.shop.ecommerce.catalog.product.entity.ProductStatus;
import com.shop.ecommerce.catalog.sku.dto.SkuResponse;
import com.shop.ecommerce.catalog.sku.entity.Sku;
import com.shop.ecommerce.catalog.stock.service.StockMovementService;
import com.shop.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.common.exception.NotFoundException;
import com.shop.ecommerce.customer.address.entity.Address;
import com.shop.ecommerce.customer.address.repository.AddressRepository;
import com.shop.ecommerce.sales.cart.entity.Cart;
import com.shop.ecommerce.sales.cart.entity.CartItem;
import com.shop.ecommerce.sales.cart.repository.CartItemRepository;
import com.shop.ecommerce.sales.cart.repository.CartRepository;
import com.shop.ecommerce.sales.coupon.entity.Coupon;
import com.shop.ecommerce.sales.coupon.service.CouponService;
import com.shop.ecommerce.sales.order.dto.OrderRequest;
import com.shop.ecommerce.sales.order.dto.OrderResponse;
import com.shop.ecommerce.sales.order.entity.Order;
import com.shop.ecommerce.sales.order.entity.OrderItem;
import com.shop.ecommerce.sales.order.entity.OrderStatusEvent;
import com.shop.ecommerce.sales.order.repository.OrderItemRepository;
import com.shop.ecommerce.sales.order.repository.OrderRepository;
import com.shop.ecommerce.sales.order.repository.OrderStatusEventRepository;
import com.shop.ecommerce.sales.payment.service.PaymentService;
import com.shop.ecommerce.sales.shipping.entity.ShippingMethod;
import com.shop.ecommerce.sales.shipping.repository.ShippingMethodRepository;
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
    private final ShippingMethodRepository shippingMethodRepository;
    private final StockMovementService stockMovementService;
    private final CouponService couponService;
    private final PaymentService paymentService;
    private final OrderStatusEventRepository orderStatusEventRepository;

    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        CartRepository cartRepository,
                        CartItemRepository cartItemRepository,
                        AddressRepository addressRepository,
                        ShippingMethodRepository shippingMethodRepository,
                        StockMovementService stockMovementService,
                        CouponService couponService,
                        PaymentService paymentService,
                        OrderStatusEventRepository orderStatusEventRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.addressRepository = addressRepository;
        this.shippingMethodRepository = shippingMethodRepository;
        this.stockMovementService = stockMovementService;
        this.couponService = couponService;
        this.paymentService = paymentService;
        this.orderStatusEventRepository = orderStatusEventRepository;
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

        // 3. each cart item: copy it into the order, and add up the money
        long subtotalHt = 0;
        long discountTotal = 0;
        long itemsTtc = 0;
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            Sku sku = cartItem.getSku();
            int quantity = cartItem.getQuantity();
            checkAvailable(sku);

            OrderItem orderItem = toOrderItem(order, sku, quantity);
            orderItems.add(orderItem);

            subtotalHt += sku.getPriceHt() * quantity;
            discountTotal += discountHt(sku) * quantity;
            itemsTtc += orderItem.getLineTotalTtc();
        }

        // 4. the coupon, if there is one: it lowers the price without tax and the TVA in the same proportion
        Coupon coupon = null;
        if (request.couponCode() != null && !request.couponCode().isBlank()) {
            coupon = couponService.getUsable(request.couponCode(), userId, itemsTtc);
            long saved = couponService.discount(coupon, itemsTtc);
            discountTotal += withoutTva(saved, subtotalHt - discountTotal, itemsTtc);
            itemsTtc -= saved;
            order.setCouponCode(coupon.getCode());
        }

        // 5. the totals
        long shippingPrice = shippingPrice(shippingMethod, itemsTtc);
        order.setSubtotalHt(subtotalHt);
        order.setDiscountTotal(discountTotal);
        order.setTvaTotal(itemsTtc - (subtotalHt - discountTotal));
        order.setShippingMethod(shippingMethod);
        order.setShippingPrice(shippingPrice);
        order.setGrandTotal(itemsTtc + shippingPrice);

        // 6. save the order, its items and the first line of its history
        orderRepository.save(order);
        orderItemRepository.saveAll(orderItems);
        OrderStatusEvent event = new OrderStatusEvent();
        event.setOrder(order);
        event.setStatus(order.getStatus());
        orderStatusEventRepository.save(event);

        // 7. the coupon is used, the payment starts, the stock goes down, the cart is empty
        if (coupon != null) {
            couponService.redeem(coupon, order, order.getUser());
        }
        paymentService.start(order, request.paymentProvider());
        for (OrderItem item : orderItems) {
            stockMovementService.sell(item.getSku(), item.getQuantity(), order);
        }
        cartItemRepository.deleteAll(cartItems);
        return OrderResponse.from(order, orderItems);
    }

    // ---- helpers ----

    private OrderResponse toResponse(Order order) {
        return OrderResponse.from(order, orderItemRepository.findByOrderIdOrderByIdAsc(order.getId()));
    }

    private void checkAvailable(Sku sku) {
        if (!sku.isActive() || !sku.isAllowOrder() || sku.getProduct().getStatus() != ProductStatus.ACTIVE) {
            throw new ConflictException("This item is not available: " + sku.getCode());
        }
    }

    // the part of a TTC amount that is not TVA: 11900 TTC = 10000 HT + 1900 TVA
    private long withoutTva(long amountTtc, long itemsHt, long itemsTtc) {
        if (itemsTtc == 0) {
            return 0;
        }
        return BigDecimal.valueOf(amountTtc)
                .multiply(BigDecimal.valueOf(itemsHt))
                .divide(BigDecimal.valueOf(itemsTtc), 0, RoundingMode.HALF_UP)
                .longValueExact();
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