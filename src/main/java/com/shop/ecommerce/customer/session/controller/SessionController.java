package com.shop.ecommerce.customer.session.controller;

import com.shop.ecommerce.auth.security.CurrentUserId;
import com.shop.ecommerce.customer.session.dto.SessionResponse;
import com.shop.ecommerce.customer.session.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/me/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;


    @GetMapping
    public List<SessionResponse> findAll(@CurrentUserId Integer userId) {
        return sessionService.findActive(userId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void close(@CurrentUserId Integer userId, @PathVariable Integer id) {
        sessionService.closeOne(userId, id);
    }
}