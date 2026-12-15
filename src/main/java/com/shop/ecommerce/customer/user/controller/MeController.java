package com.shop.ecommerce.customer.user.controller;

import com.shop.ecommerce.auth.security.CurrentUserId;
import com.shop.ecommerce.customer.user.dto.UserResponse;
import com.shop.ecommerce.customer.user.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
public class MeController {

    private final UserService userService;

    public MeController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public UserResponse me(@CurrentUserId Integer userId) {
        return userService.findById(userId);
    }
}