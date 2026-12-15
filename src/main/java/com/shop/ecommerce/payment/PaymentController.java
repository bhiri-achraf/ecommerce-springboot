package com.shop.ecommerce.payment;

import com.shop.ecommerce.auth.CurrentUserId;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/users/{userId}/orders/{orderId}/payment")
    public PaymentResponse findMine(@CurrentUserId Integer userId, @PathVariable Integer orderId) {
        return paymentService.findByUserAndOrder(userId, orderId);
    }

    @GetMapping("/admin/orders/{orderId}/payment")
    public PaymentResponse findByOrder(@PathVariable Integer orderId) {
        return paymentService.findByOrder(orderId);
    }

    @PutMapping("/admin/orders/{orderId}/payment/paid")
    public PaymentResponse markPaid(@PathVariable Integer orderId,
                                    @Valid @RequestBody PaymentPaidRequest request) {
        return paymentService.markPaid(orderId, request);
    }
}
