package com.shop.ecommerce.customer.user.controller;

import com.shop.ecommerce.auth.security.CurrentUserId;
import com.shop.ecommerce.customer.user.dto.UserResponse;
import com.shop.ecommerce.customer.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MeController {

    private final UserService userService;


    @GetMapping
    public UserResponse me(@CurrentUserId Integer userId) {
        return userService.findById(userId);
    }
}